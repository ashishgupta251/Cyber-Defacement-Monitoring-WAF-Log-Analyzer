package com.ashish.defacementmonitor.service;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendHtmlEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(new InternetAddress(fromEmail, "DefenseGrid Security", "UTF-8"));
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mimeMessage.setHeader("X-Priority", "1");
            mailSender.send(mimeMessage);
            System.out.println("✅ Branded HTML email sent successfully to " + toEmail + " [" + subject + "]");
        } catch (Exception e) {
            System.out.println("❌ Failed to send HTML email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendSignupOtpEmail(String toEmail, String username, String otp) {
        String subject = "DefenseGrid - Account Verification Code (" + otp + ")";
        String html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="margin:0; padding:24px 12px; background-color:#05070c; font-family:'Segoe UI', -apple-system, BlinkMacSystemFont, Roboto, Helvetica, Arial, sans-serif; color:#e2e8f0;">
              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:540px; margin:0 auto; background-color:#0d121c; border:1px solid #1c2638; border-radius:12px; overflow:hidden; box-shadow:0 12px 36px rgba(0,0,0,0.6);">
                <tr>
                  <td style="padding:24px 28px; border-bottom:1px solid #1c2638; background-color:#08101a;">
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0">
                      <tr>
                        <td style="font-size:18px; font-weight:800; color:#ffffff; letter-spacing:-0.5px;">
                          <span style="display:inline-block; padding:4px 9px; background:#0e1e2d; border:1px solid #22d3ee; border-radius:6px; color:#22d3ee; font-family:monospace; font-size:13px; font-weight:700; margin-right:8px;">DG</span>
                          DefenseGrid <span style="font-size:12px; font-weight:500; color:#64748b; margin-left:6px;">Security</span>
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
                <tr>
                  <td style="padding:32px 28px;">
                    <div style="font-family:monospace; font-size:11px; font-weight:700; color:#22d3ee; text-transform:uppercase; letter-spacing:1.5px; margin-bottom:8px;">ACCOUNT VERIFICATION</div>
                    <h1 style="margin:0 0 12px; font-size:22px; font-weight:700; color:#ffffff; line-height:1.3;">Verify your registration</h1>
                    <p style="margin:0 0 18px; font-size:14px; color:#94a3b8; line-height:1.6;">Hello <strong style="color:#ffffff;">%s</strong>,</p>
                    <p style="margin:0 0 22px; font-size:14px; color:#94a3b8; line-height:1.6;">Thank you for registering with <strong>DefenseGrid</strong>. To complete your account activation and access your threat monitoring console, enter the following one-time verification code:</p>
                    
                    <div style="background-color:#05070c; border:1px solid #22d3ee; border-radius:10px; padding:22px; text-align:center; margin:24px 0;">
                      <div style="font-family:monospace; font-size:11px; color:#64748b; letter-spacing:1.2px; text-transform:uppercase; margin-bottom:8px;">Your 6-Digit OTP</div>
                      <div style="font-family:'Courier New', Courier, monospace; font-size:36px; font-weight:800; letter-spacing:10px; color:#22d3ee; padding:4px 0;">%s</div>
                      <div style="font-family:monospace; font-size:11px; color:#94a3b8; margin-top:8px;">⏱ Valid for 5 minutes</div>
                    </div>

                    <p style="margin:0 0 12px; font-size:13px; color:#64748b; line-height:1.5;">Do not share this code with anyone. DefenseGrid personnel will never ask for your verification code.</p>
                    <p style="margin:0; font-size:13px; color:#64748b; line-height:1.5;">If you did not initiate this request, you can safely ignore this email.</p>
                  </td>
                </tr>
                <tr>
                  <td style="padding:18px 28px; background-color:#070b12; border-top:1px solid #1c2638; text-align:center; font-size:11px; color:#475569; font-family:monospace;">
                    DefenseGrid Web Integrity &amp; WAF Log Defense System · Automated Alert
                  </td>
                </tr>
              </table>
            </body>
            </html>
            """.formatted(username, otp);

        sendHtmlEmail(toEmail, subject, html);
    }

    public void sendPasswordResetEmail(String toEmail, String username, String resetLink) {
        String subject = "DefenseGrid - Password Reset Request";
        String html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="margin:0; padding:24px 12px; background-color:#05070c; font-family:'Segoe UI', -apple-system, BlinkMacSystemFont, Roboto, Helvetica, Arial, sans-serif; color:#e2e8f0;">
              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:540px; margin:0 auto; background-color:#0d121c; border:1px solid #1c2638; border-radius:12px; overflow:hidden; box-shadow:0 12px 36px rgba(0,0,0,0.6);">
                <tr>
                  <td style="padding:24px 28px; border-bottom:1px solid #1c2638; background-color:#08101a;">
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0">
                      <tr>
                        <td style="font-size:18px; font-weight:800; color:#ffffff; letter-spacing:-0.5px;">
                          <span style="display:inline-block; padding:4px 9px; background:#0e1e2d; border:1px solid #22d3ee; border-radius:6px; color:#22d3ee; font-family:monospace; font-size:13px; font-weight:700; margin-right:8px;">DG</span>
                          DefenseGrid <span style="font-size:12px; font-weight:500; color:#64748b; margin-left:6px;">Security</span>
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
                <tr>
                  <td style="padding:32px 28px;">
                    <div style="font-family:monospace; font-size:11px; font-weight:700; color:#22d3ee; text-transform:uppercase; letter-spacing:1.5px; margin-bottom:8px;">ACCOUNT RECOVERY</div>
                    <h1 style="margin:0 0 12px; font-size:22px; font-weight:700; color:#ffffff; line-height:1.3;">Reset your password</h1>
                    <p style="margin:0 0 18px; font-size:14px; color:#94a3b8; line-height:1.6;">Hello <strong style="color:#ffffff;">%s</strong>,</p>
                    <p style="margin:0 0 24px; font-size:14px; color:#94a3b8; line-height:1.6;">We received a request to reset the password for your DefenseGrid console account. Click the button below to set a new password:</p>
                    
                    <div style="text-align:center; margin:28px 0;">
                      <a href="%s" style="display:inline-block; background-color:#22d3ee; color:#03141a; font-size:14px; font-weight:700; text-decoration:none; padding:13px 32px; border-radius:8px; letter-spacing:0.3px; box-shadow:0 4px 14px rgba(34,211,238,0.3);">Reset My Password &rarr;</a>
                    </div>

                    <div style="background-color:#05070c; border:1px solid #1c2638; border-radius:8px; padding:14px 16px; margin-bottom:20px;">
                      <div style="font-family:monospace; font-size:11px; color:#64748b; margin-bottom:6px;">Or copy and paste this link into your browser:</div>
                      <div style="font-family:monospace; font-size:11px; color:#22d3ee; word-break:break-all;">%s</div>
                    </div>

                    <p style="margin:0 0 8px; font-size:12px; color:#64748b; line-height:1.5;">⏱ This reset link is single-use and will expire in <strong>10 minutes</strong>.</p>
                    <p style="margin:0; font-size:12px; color:#64748b; line-height:1.5;">If you didn't request a password reset, you can safely ignore this message; your account remains secure.</p>
                  </td>
                </tr>
                <tr>
                  <td style="padding:18px 28px; background-color:#070b12; border-top:1px solid #1c2638; text-align:center; font-size:11px; color:#475569; font-family:monospace;">
                    DefenseGrid Web Integrity &amp; WAF Log Defense System · Automated Alert
                  </td>
                </tr>
              </table>
            </body>
            </html>
            """.formatted(username, resetLink, resetLink);

        sendHtmlEmail(toEmail, subject, html);
    }

    public void sendEmail(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            System.out.println("✅ Plain text email sent to " + toEmail);
        } catch (Exception e) {
            System.out.println("❌ Failed to send email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendAlertEmail(String subject, String body) {
        sendEmail(fromEmail, subject, body);
    }
}
