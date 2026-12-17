package murach.model.util;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class MailUtil {

    public static void sendMail(String to, String from, String subject,
                                String body, boolean bodyIsHtml)
            throws MessagingException {

        // 1. Lấy thông tin Gmail của bạn
        String username = System.getenv("MAIL_USERNAME");
        String password = System.getenv("MAIL_PASSWORD");

        if (username == null || password == null) {
            throw new MessagingException("Thiếu biến môi trường MAIL_USERNAME hoặc MAIL_PASSWORD.");
        }

        // 2. Cấu hình thuộc tính SMTP cho Gmail (cổng 465 SSL)
        Properties props = new Properties();
        props.put("mail.transport.protocol", "smtps");
        props.put("mail.smtps.host", "smtp.gmail.com");
        props.put("mail.smtps.port", "465");
        props.put("mail.smtps.auth", "true");
        props.put("mail.smtps.quitwait", "false");

        Session session = Session.getInstance(props);
        session.setDebug(true);

        // 3. Tạo nội dung email
        Message message = new MimeMessage(session);
        message.setSubject(subject);
        if (bodyIsHtml) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body);
        }

        // 4. Đặt địa chỉ người gửi / người nhận
        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        // 5. Gửi email bằng Transport (bắt buộc để dùng smtps và đăng nhập)
        Transport transport = session.getTransport("smtps");
        transport.connect("smtp.gmail.com", 465, username, password);
        transport.sendMessage(message, message.getAllRecipients());
        transport.close();
    }
}