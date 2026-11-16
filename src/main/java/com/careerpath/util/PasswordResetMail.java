package com.careerpath.util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public final class PasswordResetMail {

    private PasswordResetMail() {}

    private static String required(String name) throws MessagingException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new MessagingException("SMTP configuration is missing: " + name);
        }
        return value.trim();
    }

    public static void sendCode(String recipient, String code) throws MessagingException {
        String host = required("SMTP_HOST");
        String port = required("SMTP_PORT");
        String from = required("SMTP_FROM");
        String username = required("SMTP_USER");
        String appPassword = required("SMTP_APP_PASSWORD").replace(" ", "");

        if (!from.equalsIgnoreCase(username)) {
            throw new MessagingException("SMTP_FROM must match SMTP_USER.");
        }

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.enable", "false");
        props.put("mail.smtp.ssl.checkserveridentity", "true");
        props.put("mail.smtp.connectiontimeout", "15000");
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "15000");

        Session mailSession = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        MimeMessage msg = new MimeMessage(mailSession);
        msg.setFrom(new InternetAddress(from));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient, true));
        msg.setSubject("Career Path - Password Reset Verification Code", "UTF-8");

        String emailBody =
            "Hello,\n\n"
            + "We received a request to reset your password for your Career Path Recommendation System account.\n\n"
            + "Your 6-digit verification code is:\n\n"
            + "    " + code + "\n\n"
            + "This code is valid for 15 minutes.\n\n"
            + "If you did not request this, you can safely ignore this email.\n\n"
            + "Best regards,\n"
            + "Career Path Recommendation System";

        msg.setText(emailBody, "UTF-8");
        Transport.send(msg);
    }
}