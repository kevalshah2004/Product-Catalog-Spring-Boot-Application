package com.example.EmailService.util;

import java.io.UnsupportedEncodingException;
import java.util.Date;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class EmailUtil {

    /**
     * Utility method to send simple HTML email
     * @param session
     * @param toEmail
     * @param subject
     * @param body
     */
    public static void sendEmail(Session session,
                                 String toEmail,
                                 String subject,
                                 String body) {
        try {
            MimeMessage msg = new MimeMessage(session);

            msg.setFrom(new InternetAddress(
                    "kevalshah0465@gmail.com", "NoReply-JD"));

            msg.setReplyTo(InternetAddress.parse(
                    "kevalshah0465@gmail.com", false));

            msg.setSubject(subject, "UTF-8");

            // Correct HTML sending
            msg.setContent(body, "text/html; charset=UTF-8");

            msg.setSentDate(new Date());

            msg.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(toEmail, false));

            Transport.send(msg);

            System.out.println("Email Sent Successfully!!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
