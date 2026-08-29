const http = require('http');
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

// Auto-load server-side .env if present
function loadEnv() {
    const envPaths = [
        path.join(__dirname, '.env'),
        path.join(__dirname, '..', '.env')
    ];
    for (const envPath of envPaths) {
        if (fs.existsSync(envPath)) {
            try {
                const content = fs.readFileSync(envPath, 'utf8');
                content.split('\n').forEach(line => {
                    const trimmed = line.trim();
                    if (trimmed && !trimmed.startsWith('#') && trimmed.includes('=')) {
                        const idx = trimmed.indexOf('=');
                        const key = trimmed.substring(0, idx).trim();
                        const val = trimmed.substring(idx + 1).trim();
                        if (!process.env[key]) {
                            process.env[key] = val.replace(/^["']|["']$/g, '');
                        }
                    }
                });
            } catch (e) {
                console.error('[Server Env] Failed reading .env file:', e.message);
            }
        }
    }
}
loadEnv();

const PORT = 3000;

// In-memory secure OTP store
// Key: clean email, Value: { otp, expiresAt, attempts, lastSentAt }
const otpSessions = new Map();

const OTP_VALIDITY_MS = 5 * 60 * 1000; // 5 minutes
const COOLDOWN_MS = 30 * 1000;          // 30 seconds cooldown between resends
const MAX_VERIFY_ATTEMPTS = 5;

function parseRequestBody(req) {
    return new Promise((resolve, reject) => {
        let body = '';
        req.on('data', chunk => {
            body += chunk.toString();
            if (body.length > 1e6) {
                req.destroy();
                reject(new Error('Payload too large'));
            }
        });
        req.on('end', () => {
            if (!body) return resolve({});
            try {
                resolve(JSON.parse(body));
            } catch (err) {
                resolve({});
            }
        });
        req.on('error', reject);
    });
}

function sendJsonResponse(res, statusCode, data) {
    res.writeHead(statusCode, {
        'Content-Type': 'application/json',
        'Access-Control-Allow-Origin': '*',
        'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
        'Access-Control-Allow-Headers': 'Content-Type, Authorization, X-Requested-With'
    });
    res.end(JSON.stringify(data));
}

function buildEmailHtml(recipientName, otp) {
    const name = recipientName && recipientName.trim() ? recipientName.trim() : 'Mess Owner';
    return `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Food Mess Manager - Verification Code</title>
</head>
<body style="margin:0; padding:0; background-color:#F8FAFC; font-family:'Segoe UI', Roboto, Helvetica, Arial, sans-serif; color:#1E293B;">
  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color:#F8FAFC; padding: 40px 16px;">
    <tr>
      <td align="center">
        <table role="presentation" width="100%" style="max-width:520px; background-color:#FFFFFF; border-radius:16px; border:1px solid #E2E8F0; box-shadow:0 4px 6px -1px rgba(0,0,0,0.05); overflow:hidden;" cellspacing="0" cellpadding="0">
          
          <!-- Header Banner -->
          <tr>
            <td style="background: linear-gradient(135deg, #F97316 0%, #EA580C 100%); padding: 32px 28px; text-align: center;">
              <h1 style="margin:0; color:#FFFFFF; font-size:24px; font-weight:700; letter-spacing:-0.5px;">Food Mess Manager</h1>
              <p style="margin:6px 0 0 0; color:#FED7AA; font-size:14px; font-weight:500;">Secure Identity Authentication</p>
            </td>
          </tr>

          <!-- Body Content -->
          <tr>
            <td style="padding: 32px 28px;">
              <p style="font-size:16px; line-height:24px; color:#334155; margin:0 0 16px 0;">Hello <strong>${name}</strong>,</p>
              <p style="font-size:14px; line-height:22px; color:#64748B; margin:0 0 24px 0;">
                Your 6-digit one-time verification code for <strong>Food Mess Manager</strong> account authentication is:
              </p>

              <!-- OTP Display Box -->
              <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin: 24px 0;">
                <tr>
                  <td align="center" style="background-color:#FFF7ED; border: 2px dashed #FDBA74; border-radius:12px; padding: 20px;">
                    <div style="font-family:'Courier New', monospace; font-size:36px; font-weight:800; letter-spacing:10px; color:#EA580C; margin-left:10px;">
                      ${otp}
                    </div>
                  </td>
                </tr>
              </table>

              <!-- Security Notice -->
              <div style="background-color:#F1F5F9; border-radius:8px; padding:14px 16px; margin: 24px 0 0 0;">
                <p style="margin:0; font-size:13px; line-height:20px; color:#475569;">
                  ⏱️ <strong>Valid for 5 minutes.</strong> Never share this OTP with anyone.<br/>
                  If you did not request this verification code, you can safely ignore this email.
                </p>
              </div>
            </td>
          </tr>

          <!-- Footer -->
          <tr>
            <td style="background-color:#F8FAFC; border-top:1px solid #E2E8F0; padding:20px 28px; text-align:center;">
              <p style="margin:0; font-size:12px; color:#94A3B8;">
                &copy; ${new Date().getFullYear()} Food Mess Management System &bull; Secure Cloud Infrastructure
              </p>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>`;
}

async function dispatchBrevoEmail(recipientEmail, recipientName, otp) {
    const apiKey = process.env.BREVO_API_KEY;
    const senderEmail = process.env.BREVO_SENDER_EMAIL;
    const senderName = process.env.BREVO_SENDER_NAME || 'Food Mess Manager';

    if (!apiKey || !apiKey.trim()) {
        console.warn('[Brevo Backend] BREVO_API_KEY environment variable is not configured.');
        return {
            success: false,
            code: 'MISSING_API_KEY',
            message: 'Brevo API key is not configured on the backend server.'
        };
    }

    if (!senderEmail || !senderEmail.trim()) {
        console.warn('[Brevo Backend] BREVO_SENDER_EMAIL environment variable is not configured.');
        return {
            success: false,
            code: 'MISSING_SENDER_EMAIL',
            message: 'Verified Brevo sender email is not configured on the backend server.'
        };
    }

    const payload = {
        sender: {
            name: senderName,
            email: senderEmail.trim()
        },
        to: [
            {
                email: recipientEmail.trim(),
                name: (recipientName && recipientName.trim()) ? recipientName.trim() : 'Mess Owner'
            }
        ],
        subject: 'Your Food Mess Manager Verification Code',
        htmlContent: buildEmailHtml(recipientName, otp)
    };

    try {
        const response = await fetch('https://api.brevo.com/v3/smtp/email', {
            method: 'POST',
            headers: {
                'api-key': apiKey.trim(),
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        const responseText = await response.text();
        let responseJson = {};
        try {
            responseJson = JSON.parse(responseText);
        } catch (e) {
            responseJson = { raw: responseText };
        }

        if (response.ok || response.status === 200 || response.status === 201) {
            console.log(`[Brevo Backend] Email successfully dispatched to ${recipientEmail}. MessageId: ${responseJson.messageId || 'OK'}`);
            return {
                success: true,
                messageId: responseJson.messageId || 'OK'
            };
        } else {
            console.error(`[Brevo Backend] Brevo API returned error status ${response.status}:`, responseJson);
            let userMessage = 'Unable to send OTP email via Brevo. Please check sender verification.';
            if (response.status === 401) {
                userMessage = 'Brevo authentication failed: Invalid or unauthorized API key.';
            } else if (response.status === 400) {
                userMessage = responseJson.message || 'Brevo error: Please ensure sender email is verified in Brevo.';
            } else if (response.status === 429) {
                userMessage = 'Too many email requests. Please wait a moment and try again.';
            }
            return {
                success: false,
                statusCode: response.status,
                message: userMessage,
                errorDetails: responseJson
            };
        }
    } catch (err) {
        console.error('[Brevo Backend] Network or connection error while contacting Brevo API:', err.message);
        return {
            success: false,
            message: 'Network error connecting to Brevo email delivery service. Please try again.'
        };
    }
}

const server = http.createServer(async (req, res) => {
    // Handle CORS preflight
    if (req.method === 'OPTIONS') {
        res.writeHead(204, {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
            'Access-Control-Allow-Headers': 'Content-Type, Authorization, X-Requested-With'
        });
        return res.end();
    }

    const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
    const pathname = url.pathname;

    // Health check endpoint
    if (req.method === 'GET' && (pathname === '/' || pathname === '/health' || pathname === '/api/status')) {
        const isBrevoConfigured = Boolean(process.env.BREVO_API_KEY && process.env.BREVO_SENDER_EMAIL);
        return sendJsonResponse(res, 200, {
            status: 'online',
            service: 'Food Mess Manager Backend',
            brevoConfigured: isBrevoConfigured,
            senderConfigured: Boolean(process.env.BREVO_SENDER_EMAIL),
            timestamp: Date.now()
        });
    }

    // Send OTP endpoint
    if (req.method === 'POST' && (pathname === '/api/auth/send-otp' || pathname === '/api/auth/login/send-otp' || pathname === '/api/auth/register/send-otp')) {
        try {
            const body = await parseRequestBody(req);
            const rawEmail = body.email;
            const recipientName = body.name || '';

            if (!rawEmail || typeof rawEmail !== 'string' || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(rawEmail.trim())) {
                return sendJsonResponse(res, 400, {
                    success: false,
                    message: 'Please provide a valid email address.'
                });
            }

            const email = rawEmail.trim().toLowerCase();
            const now = Date.now();

            // Check resend cooldown
            const existingSession = otpSessions.get(email);
            if (existingSession && existingSession.lastSentAt && (now - existingSession.lastSentAt < COOLDOWN_MS)) {
                const remainingSec = Math.ceil((COOLDOWN_MS - (now - existingSession.lastSentAt)) / 1000);
                return sendJsonResponse(res, 429, {
                    success: false,
                    message: `Please wait ${remainingSec} seconds before requesting a new OTP.`
                });
            }

            // Generate cryptographically secure 6-digit numeric code (100000 - 999999)
            const otpCode = crypto.randomInt(100000, 1000000).toString();

            // Invalidate any previous OTP and save the new active session
            otpSessions.set(email, {
                otp: otpCode,
                expiresAt: now + OTP_VALIDITY_MS,
                attempts: 0,
                lastSentAt: now
            });

            // Dispatch via real Brevo Transactional Email API
            const dispatchResult = await dispatchBrevoEmail(email, recipientName, otpCode);

            if (dispatchResult.success) {
                return sendJsonResponse(res, 200, {
                    success: true,
                    message: `Verification code sent to ${email}`
                });
            } else {
                // Invalidate session on failure so stale codes don't linger
                otpSessions.delete(email);
                return sendJsonResponse(res, 502, {
                    success: false,
                    message: dispatchResult.message || 'Unable to send OTP via Brevo.'
                });
            }
        } catch (err) {
            console.error('[Brevo Backend] Error processing send-otp request:', err);
            return sendJsonResponse(res, 500, {
                success: false,
                message: 'Internal server error processing OTP dispatch.'
            });
        }
    }

    // Verify OTP endpoint
    if (req.method === 'POST' && (pathname === '/api/auth/verify-otp' || pathname === '/api/auth/login/verify-otp' || pathname === '/api/auth/register/verify-otp')) {
        try {
            const body = await parseRequestBody(req);
            const rawEmail = body.email;
            const rawOtp = body.otp;

            if (!rawEmail || !rawOtp) {
                return sendJsonResponse(res, 400, {
                    success: false,
                    message: 'Email and 6-digit OTP are required.'
                });
            }

            const email = rawEmail.trim().toLowerCase();
            const enteredOtp = rawOtp.toString().trim();
            const now = Date.now();

            const session = otpSessions.get(email);

            if (!session) {
                return sendJsonResponse(res, 404, {
                    success: false,
                    message: 'No active OTP request found for this email. Please tap Resend OTP.'
                });
            }

            if (now > session.expiresAt) {
                otpSessions.delete(email);
                return sendJsonResponse(res, 410, {
                    success: false,
                    message: 'Verification code has expired (valid for 5 minutes). Please request a new OTP.'
                });
            }

            if (session.attempts >= MAX_VERIFY_ATTEMPTS) {
                otpSessions.delete(email);
                return sendJsonResponse(res, 429, {
                    success: false,
                    message: 'Too many incorrect attempts. Please request a new OTP.'
                });
            }

            if (session.otp === enteredOtp) {
                // One-time use: Delete immediately after successful verification
                otpSessions.delete(email);
                return sendJsonResponse(res, 200, {
                    success: true,
                    message: 'OTP verified successfully.'
                });
            } else {
                session.attempts += 1;
                return sendJsonResponse(res, 401, {
                    success: false,
                    message: 'Invalid verification code. Please check the 6-digit code and try again.'
                });
            }
        } catch (err) {
            console.error('[Brevo Backend] Error processing verify-otp request:', err);
            return sendJsonResponse(res, 500, {
                success: false,
                message: 'Internal server error verifying OTP.'
            });
        }
    }

    // 404 Fallback
    sendJsonResponse(res, 404, {
        success: false,
        message: 'Endpoint not found.'
    });
});

server.listen(PORT, () => {
    console.log(`[Food Mess Backend] Secure OTP Server running on port ${PORT}`);
});
