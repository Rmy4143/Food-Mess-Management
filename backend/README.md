# KumKum Mess Management - Backend REST API & MySQL Service

This directory contains the production-grade REST API backend and MySQL relational schema that powers the **KumKum Mess Management System**, bridging **Google Forms / Google Sheets**, **MySQL Database**, and the **Native Android Admin Application**.

---

## 🏛️ System Architecture

```
[ STUDENT ]
     │
     ▼ (Scans QR Code at Mess Counter)
[ GOOGLE FORM ]
     │
     ▼ (Automatic submission capture)
[ GOOGLE SHEETS ]
     │
     ▼ (Authenticated REST API Sync / Android Pull-to-Refresh)
[ BACKEND REST API (Express / Node.js / Java) ]
     │
     ▼ (Idempotent Transactions & Data Isolation)
[ MYSQL DATABASE (tables: registrations, students, payments, admin_users) ]
     │
     ▼ (JSON REST Endpoints & Real-time status)
[ NATIVE ANDROID ADMIN APP (Approvals Tab with SwipeRefreshLayout) ]
```

---

## 🗄️ Database Tables (`schema.sql`)

1. **`admin_users`**: Mess owners/administrators with authentication credentials, default fee settings, and isolation keys.
2. **`registrations`**: Holds incoming Google Form submissions with `PENDING`, `APPROVED`, or `REJECTED` status and student declared amounts.
3. **`students`**: Approved/enrolled students with active tenancy, college, duration, and contact details.
4. **`payments`**: Verified payment transactions with receipt numbers, verification timestamps, and admin signatures.
5. **`google_sheet_sync_logs`**: Audit trail of synchronization events ensuring zero duplicate records.

---

## 🚀 Quick Start & Deployment

### 1. MySQL Setup
```bash
mysql -u root -p < schema.sql
```

### 2. Configure Environment (`.env`)
```env
PORT=3000
DB_HOST=localhost
DB_USER=root
DB_PASSWORD=your_mysql_password
DB_NAME=kumkum_mess_db

# Google Sheets API (Google Cloud Service Account)
GOOGLE_SPREADSHEET_ID=1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms
GOOGLE_SERVICE_ACCOUNT_EMAIL=mess-sync@kumkum-mess.iam.gserviceaccount.com
GOOGLE_PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\nMIIEvgIBADANBgk...-----END PRIVATE KEY-----\n"
```

### 3. Install & Run
```bash
npm install express mysql2 cors googleapis dotenv
node server.js
```

---

## 📡 REST API Specification

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/dashboard` | Returns total students, pending approvals count, approved count, and today's verified amount. |
| `GET` | `/api/approvals` | Returns all `PENDING` Google Form submissions for admin review. |
| `POST` | `/api/approvals/:id/verify` | Atomically transitions registration to `APPROVED`, creates student profile, and logs verified payment. |
| `POST` | `/api/approvals/:id/reject` | Sets registration status to `REJECTED`. |
| `GET` | `/api/students` | Returns list of all active approved students. |
| `GET` | `/api/payments` | Returns complete verified payment ledger. |
| `POST` | `/api/sync/google-sheets` | Triggered by Android **Pull-To-Refresh** to fetch latest responses from Google Sheets to MySQL. |
