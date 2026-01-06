package shoesvip.util;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailUtil {

    public static void sendAccountInfo(String toEmail, String username, String password) {
        final String fromEmail = "shopshoesvvip99@gmail.com"; // Gmail gửi đi
        final String appPassword = "ltomoqjmaoycoaiu";  // App password đã tạo ở Google

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Thông tin tài khoản ShoesVIP");

            String html = "<h3>Xin chào!</h3>"
                    + "<p>Tài khoản của bạn đã được tạo trên hệ thống ShoesVIP:</p>"
                    + "<ul>"
                    + "<li><b>Tên đăng nhập:</b> " + username + "</li>"
                    + "<li><b>Mật khẩu:</b> " + password + "</li>"
                    + "</ul>"
                    + "<p>Vui lòng đăng nhập và đổi mật khẩu sớm nhất có thể.</p>"
                    + "<p>Trân trọng,<br>Phòng quản trị ShoesVIP</p>";

            message.setContent(html, "text/html; charset=utf-8");

            Transport.send(message);
            System.out.println("Đã gửi email tới: " + toEmail);

        } catch (MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException("Gửi mail thất bại: " + e.getMessage());
        }
    }

    public static void sendAccountInfoQR(String toEmail, String username, String password, String qrFilePath) {
        final String fromEmail = "shopshoesvvip99@gmail.com";
        final String appPassword = "ltomoqjmaoycoaiu";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Thông tin tài khoản ShoesVIP");

            // Gắn Content-ID cho ảnh QR
            String contentId = "qrImage123";

            // Nội dung HTML có ảnh QR nhúng
            String html = "<h3>Xin chào!</h3>"
                    + "<p>Tài khoản của bạn đã được tạo trên hệ thống ShoesVIP:</p>"
                    + "<ul>"
                    + "<li><b>Tên đăng nhập:</b> " + username + "</li>"
                    + "<li><b>Mật khẩu:</b> " + password + "</li>"
                    + "</ul>"
                    + "<p>Vui lòng đăng nhập và đổi mật khẩu sớm nhất có thể.</p>"
                    + "<p>Dưới đây là thẻ nhân viên của bạn:</p>"
                    + "<img src='cid:" + contentId + "' width='200' height='200'/>"
                    + "<p>Trân trọng,<br>Phòng quản trị ShoesVIP</p>";

            // Phần nội dung HTML
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(html, "text/html; charset=utf-8");

            // Phần ảnh QR đính kèm inline (chứ không phải dạng file kèm)
            MimeBodyPart imagePart = new MimeBodyPart();
            imagePart.attachFile(new File(qrFilePath));
            imagePart.setContentID("<" + contentId + ">");
            imagePart.setDisposition(MimeBodyPart.INLINE); // hiển thị trực tiếp

            // Gom lại
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(htmlPart);
            multipart.addBodyPart(imagePart);

            message.setContent(multipart);

            Transport.send(message);
            System.out.println("Email có ảnh QR đã được gửi đến " + toEmail);

        } catch (MessagingException | IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Gửi mail thất bại: " + e.getMessage());
        }
    }

    // Hàm tạo mật khẩu ngẫu nhiên
    public static String generateRandomPassword() {
        int length = 8;
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String generateOTP() {
        Random rand = new Random();
        int otp = 100000 + rand.nextInt(900000); // 6 chữ số
        return String.valueOf(otp);
    }

    public static void sendOTP(String toEmail, String otp) throws Exception {
        final String fromEmail = "shopshoesvvip99@gmail.com";
        final String appPassword = "ltomoqjmaoycoaiu";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Mã xác nhận OTP - ShoesVIP");

            String content = "<h3>Xin chào!</h3>"
                    + "<p>Mã xác nhận OTP của bạn là: <b style='font-size: 20px;'>" + otp + "</b></p>"
                    + "<p>Vui lòng không chia sẻ mã này với bất kỳ ai.</p>"
                    + "<br><p>Trân trọng,<br>Đội ngũ ShoesVIP</p>";

            message.setContent(content, "text/html; charset=utf-8");
            Transport.send(message);
            System.out.println("Đã gửi OTP tới: " + toEmail);

        } catch (MessagingException e) {
            e.printStackTrace();
            throw new RuntimeException("Gửi OTP thất bại: " + e.getMessage());
        }
    }

    public class OTPStore {

        private static Map<String, String> otpMap = new HashMap<>();

        public static void storeOTP(String email, String otp) {
            otpMap.put(email, otp);
        }

        public static String getOTP(String email) {
            return otpMap.get(email);
        }

        public static void removeOTP(String email) {
            otpMap.remove(email);
        }
    }
}
