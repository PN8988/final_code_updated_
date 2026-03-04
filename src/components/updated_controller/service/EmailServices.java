//package com.service;
//
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailServices {
//
//    private final JavaMailSender mailSender;
//
//    @Value("${spring.mail.username}")
//    private String fromEmail;
//
//    public EmailService(JavaMailSender mailSender) {
//        this.mailSender = mailSender;
//    }
//
//    public void sendPasswordResetEmail(String toEmail, String resetLink) throws MessagingException {
//        MimeMessage message = mailSender.createMimeMessage();
//        MimeMessageHelper helper = new MimeMessageHelper(message, true);
//
//        helper.setFrom(fromEmail);
//        helper.setTo(toEmail);
//        helper.setSubject("Password Reset Request");
//        String content = "<p>Hello,</p>"
//                + "<p>You requested a password reset. Click the link below to reset your password:</p>"
//                + "<p><a href=\"" + resetLink + "\">Reset Password</a></p>"
//                + "<br>"
//                + "<p>If you did not request this, please ignore this email.</p>";
//        helper.setText(content, true);
//
//        mailSender.send(message);
//    }
//}



