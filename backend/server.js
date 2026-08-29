/**
 * ====================================================================
 * KUMKUM MESS MANAGEMENT - BACKEND REST API SERVER
 * ====================================================================
 * Technology Stack: Node.js / Express / MySQL2 / Google APIs Client
 * Role: Secure middleware connecting Google Sheets, MySQL & Android App.
 *
 * All sensitive database & Google API credentials remain strictly server-side.
 * ====================================================================
 */

const express = require('express');
const cors = require('cors');
const mysql = require('mysql2/promise');
const { google } = require('googleapis');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// MySQL Database Connection Pool
const pool = mysql.createPool({
    host: process.env.DB_HOST || 'localhost',
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    database: process.env.DB_NAME || 'kumkum_mess_db',
    waitForConnections: true,
    connectionLimit: 10,
    queueLimit: 0
});

// Google Sheets API Authentication
const getGoogleSheetsClient = async () => {
    const auth = new google.auth.GoogleAuth({
        credentials: {
            client_email: process.env.GOOGLE_SERVICE_ACCOUNT_EMAIL,
            private_key: (process.env.GOOGLE_PRIVATE_KEY || '').replace(/\\n/g, '\n')
        },
        scopes: ['https://www.googleapis.com/auth/spreadsheets.readonly']
    });
    return google.sheets({ version: 'v4', auth });
};

// --------------------------------------------------------------------
// 1. HEALTH CHECK & API INFO
// --------------------------------------------------------------------
app.get('/api/health', (req, res) => {
    res.json({
        status: 'UP',
        service: 'KumKum Mess REST API',
        timestamp: new Date().toISOString(),
        version: '1.0.0'
    });
});

// --------------------------------------------------------------------
// 2. DASHBOARD METRICS API (GET /api/dashboard)
// --------------------------------------------------------------------
app.get('/api/dashboard', async (req, res) => {
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    try {
        const [totalStudentsRows] = await pool.query(
            "SELECT COUNT(*) as total FROM students WHERE user_email = ? AND status = 'Active'",
            [userEmail]
        );
        const [pendingRows] = await pool.query(
            "SELECT COUNT(*) as pending FROM registrations WHERE user_email = ? AND status = 'PENDING'",
            [userEmail]
        );
        const [approvedRows] = await pool.query(
            "SELECT COUNT(*) as approved FROM registrations WHERE user_email = ? AND status = 'APPROVED'",
            [userEmail]
        );
        const [todayVerifiedRows] = await pool.query(
            "SELECT COALESCE(SUM(amount), 0) as today_amount FROM payments WHERE user_email = ? AND DATE(payment_date) = CURDATE()",
            [userEmail]
        );

        res.json({
            success: true,
            totalStudents: totalStudentsRows[0].total,
            pendingApprovals: pendingRows[0].pending,
            approvedStudents: approvedRows[0].approved,
            todayVerifiedAmount: todayVerifiedRows[0].today_amount
        });
    } catch (err) {
        console.error('Error fetching dashboard stats:', err);
        res.status(500).json({ success: false, error: 'Database error fetching dashboard metrics.' });
    }
});

// --------------------------------------------------------------------
// 3. APPROVALS API (GET /api/approvals)
// Returns all PENDING Google Form registrations awaiting admin payment verification
// --------------------------------------------------------------------
app.get('/api/approvals', async (req, res) => {
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    try {
        const [rows] = await pool.query(
            "SELECT * FROM registrations WHERE user_email = ? AND status = 'PENDING' ORDER BY submission_timestamp DESC",
            [userEmail]
        );
        res.json({ success: true, count: rows.length, data: rows });
    } catch (err) {
        console.error('Error fetching pending approvals:', err);
        res.status(500).json({ success: false, error: 'Failed to retrieve approvals from database.' });
    }
});

// --------------------------------------------------------------------
// 4. VERIFY PAYMENT API (POST /api/approvals/:id/verify)
// Atomically marks registration as APPROVED, creates student, records payment in MySQL
// --------------------------------------------------------------------
app.post('/api/approvals/:id/verify', async (req, res) => {
    const registrationId = req.params.id;
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    const { verifiedBy = 'Admin', notes = 'Verified via Android Admin App' } = req.body;

    const connection = await pool.getConnection();
    try {
        await connection.beginTransaction();

        // 1. Fetch pending registration
        const [regRows] = await connection.query(
            "SELECT * FROM registrations WHERE id = ? AND user_email = ? AND status = 'PENDING' FOR UPDATE",
            [registrationId, userEmail]
        );

        if (regRows.length === 0) {
            await connection.rollback();
            return res.status(404).json({ success: false, error: 'Registration not found or already verified.' });
        }

        const reg = regRows[0];

        // 2. Update registration status -> APPROVED
        await connection.query(
            "UPDATE registrations SET status = 'APPROVED', verified_by = ?, verification_date = NOW(), notes = ? WHERE id = ?",
            [verifiedBy, notes, registrationId]
        );

        // 3. Create or Update active student record in `students`
        const [studentResult] = await connection.query(
            `INSERT INTO students (user_email, registration_id, google_form_submission_id, name, mobile, address, college, age, months, monthly_amount, total_fees, amount_paid, remaining_amount, mess_tag, status)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0.00, ?, 'Active')`,
            [
                userEmail,
                registrationId,
                reg.google_form_submission_id,
                reg.name,
                reg.mobile,
                reg.address,
                reg.college,
                reg.age,
                reg.months,
                reg.declared_amount / reg.months,
                reg.declared_amount,
                reg.declared_amount,
                reg.mess_tag
            ]
        );

        const newStudentId = studentResult.insertId;

        // 4. Record verified payment in `payments` table
        const monthYear = new Date().toLocaleString('en-US', { month: 'short', year: 'numeric' });
        const receiptNumber = 'KKM-REC-' + Date.now();

        await connection.query(
            `INSERT INTO payments (user_email, student_id, registration_id, student_name, expected_amount, amount, months, payment_mode, payment_status, verified_by, verification_date, month_year, receipt_number, notes)
             VALUES (?, ?, ?, ?, ?, ?, ?, 'Manual Verification (UPI/Cash)', 'VERIFIED', ?, NOW(), ?, ?, ?)`,
            [
                userEmail,
                newStudentId,
                registrationId,
                reg.name,
                reg.declared_amount,
                reg.declared_amount,
                reg.months,
                verifiedBy,
                monthYear,
                receiptNumber,
                notes
            ]
        );

        await connection.commit();

        res.json({
            success: true,
            message: `Payment for ${reg.name} successfully verified! Student enrolled.`,
            studentId: newStudentId,
            receiptNumber
        });
    } catch (err) {
        await connection.rollback();
        console.error('Error verifying payment:', err);
        res.status(500).json({ success: false, error: 'Transaction failed while verifying payment.' });
    } finally {
        connection.release();
    }
});

// --------------------------------------------------------------------
// 5. REJECT REGISTRATION API (POST /api/approvals/:id/reject)
// --------------------------------------------------------------------
app.post('/api/approvals/:id/reject', async (req, res) => {
    const registrationId = req.params.id;
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    const { reason = 'Payment not received / invalid entry' } = req.body;

    try {
        const [result] = await pool.query(
            "UPDATE registrations SET status = 'REJECTED', notes = ? WHERE id = ? AND user_email = ? AND status = 'PENDING'",
            [reason, registrationId, userEmail]
        );

        if (result.affectedRows === 0) {
            return res.status(404).json({ success: false, error: 'Registration not found or already processed.' });
        }

        res.json({ success: true, message: 'Registration rejected successfully.' });
    } catch (err) {
        console.error('Error rejecting registration:', err);
        res.status(500).json({ success: false, error: 'Failed to reject registration.' });
    }
});

// --------------------------------------------------------------------
// 6. APPROVED STUDENTS API (GET /api/students)
// --------------------------------------------------------------------
app.get('/api/students', async (req, res) => {
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    try {
        const [rows] = await pool.query(
            "SELECT * FROM students WHERE user_email = ? AND status = 'Active' ORDER BY name ASC",
            [userEmail]
        );
        res.json({ success: true, count: rows.length, data: rows });
    } catch (err) {
        console.error('Error fetching students:', err);
        res.status(500).json({ success: false, error: 'Failed to fetch student records.' });
    }
});

// --------------------------------------------------------------------
// 7. PAYMENTS HISTORY API (GET /api/payments)
// --------------------------------------------------------------------
app.get('/api/payments', async (req, res) => {
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    try {
        const [rows] = await pool.query(
            "SELECT * FROM payments WHERE user_email = ? ORDER BY verification_date DESC",
            [userEmail]
        );
        res.json({ success: true, count: rows.length, data: rows });
    } catch (err) {
        console.error('Error fetching payment history:', err);
        res.status(500).json({ success: false, error: 'Failed to fetch payment history.' });
    }
});

// --------------------------------------------------------------------
// 8. GOOGLE SHEETS SYNCHRONIZATION API (POST /api/sync/google-sheets)
// Called during Android Pull-to-Refresh to pull latest responses from Google Sheets to MySQL
// --------------------------------------------------------------------
app.post('/api/sync/google-sheets', async (req, res) => {
    const userEmail = req.headers['x-user-email'] || 'admin@kumkummess.com';
    const spreadsheetId = process.env.GOOGLE_SPREADSHEET_ID;

    try {
        let newCount = 0;

        if (spreadsheetId && process.env.GOOGLE_SERVICE_ACCOUNT_EMAIL) {
            // Real Google Sheets API call
            const sheets = await getGoogleSheetsClient();
            const response = await sheets.spreadsheets.values.get({
                spreadsheetId,
                range: 'Form Responses 1!A2:H' // Timestamp, Name, Mobile, Address, College, Months, Amount, Tag
            });

            const rows = response.data.values || [];
            for (let i = 0; i < rows.length; i++) {
                const row = rows[i];
                const timestamp = row[0] || new Date().toISOString();
                const name = row[1];
                const mobile = row[2];
                const address = row[3] || 'Pune';
                const college = row[4] || 'General';
                const months = parseInt(row[5], 10) || 1;
                const amount = parseFloat(row[6]) || (months * 2500);
                const tag = row[7] || 'KUMKUM';
                const submissionId = `GF-${spreadsheetId.substring(0, 6)}-${i + 1}`;

                // Idempotent Insert: only insert if submission ID does not already exist
                const [insertResult] = await pool.query(
                    `INSERT IGNORE INTO registrations 
                     (user_email, google_form_submission_id, name, mobile, address, college, months, declared_amount, mess_tag, status, submission_timestamp)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?)`,
                    [userEmail, submissionId, name, mobile, address, college, months, amount, tag, new Date(timestamp)]
                );

                if (insertResult.affectedRows > 0) newCount++;
            }
        }

        // Fetch latest pending approvals to return immediately to Android
        const [pendingRows] = await pool.query(
            "SELECT * FROM registrations WHERE user_email = ? AND status = 'PENDING' ORDER BY submission_timestamp DESC",
            [userEmail]
        );

        res.json({
            success: true,
            synced: true,
            newSubmissionsCount: newCount,
            pendingApprovals: pendingRows
        });
    } catch (err) {
        console.error('Error during Google Sheets synchronization:', err);
        res.status(500).json({ success: false, error: 'Google Sheets synchronization failed.' });
    }
});

// Start Server
app.listen(PORT, () => {
    console.log(`KumKum Mess Backend REST API running on port ${PORT}`);
});
