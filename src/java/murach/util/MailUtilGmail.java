package murach.util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * Utility class để gửi email qua Gmail sử dụng JavaMail API.
 * Dựa trên SMTP của Gmail với TLS (port 587).
 * 
 * Hướng dẫn sử dụng:
 * - Thay USERNAME và PASSWORD bằng tài khoản thật (xem comment bên dưới).
 * - Gọi: MailUtilGmail.sendMail(to, from, subject, body, isHTML);
 */
public class MailUtilGmail {

    // Thay bằng email Gmail của bạn
    private static final String USERNAME = "tenban@gmail.com";  // Ví dụ: your.email@gmail.com
    
    // Thay bằng App Password (16 ký tự, không dùng mật khẩu thường). 
    // Cách tạo: Gmail > Security > App passwords > Generate cho "Mail".
    private static final String PASSWORD = "your-16-char-app-password";  // Ví dụ: abcd efgh ijkl mnop (bỏ dấu cách)

    /**
     * Gửi email đến địa chỉ 'to' từ 'from', với subject và body.
     * @param to: Email người nhận.
     * @param from: Email người gửi (nên dùng USERNAME để tránh spam).
     * @param subject: Tiêu đề email.
     * @param body: Nội dung email.
     * @param bodyIsHTML: true nếu body là HTML, false nếu plain text.
     * @throws MessagingException nếu gửi thất bại (xem log để debug).
     */
    public static void sendMail(String to, String from,
            String subject, String body, boolean bodyIsHTML)
            throws MessagingException {

        // 1. Cấu hình properties cho SMTP Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");                    // Bật xác thực
        props.put("mail.smtp.starttls.enable", "true");         // Bật TLS (bắt buộc cho Gmail)
        props.put("mail.smtp.host", "smtp.gmail.com");          // Server SMTP
        props.put("mail.smtp.port", "587");                     // Port cho TLS (dùng 465 nếu SSL)

        // 2. Tạo session với Authenticator (sử dụng USERNAME/PASSWORD)
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });

        // Bật debug để in log chi tiết (xem trong Tomcat log nếu lỗi)
        session.setDebug(true);

        // 3. Tạo message
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(from));             // From address (có thể khác USERNAME)
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));  // To address
        message.setSubject(subject);                            // Subject

        // Set body: HTML hoặc plain text
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");  // Hỗ trợ UTF-8 cho tiếng Việt
        } else {
            message.setText(body);                                // Plain text
        }

        // 4. Gửi email qua Transport
        Transport.send(message);
        System.out.println("Email sent successfully to " + to);  // Log thành công
    }
}