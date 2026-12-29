package com.portfolio.contact.service;

import com.portfolio.contact.model.Contact;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ContactNotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(ContactNotificationService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String recipientAddress;
    private final String senderAddress;

    public ContactNotificationService(
            JavaMailSender mailSender,
            @Value("${app.notifications.enabled:false}") boolean enabled,
            @Value("${app.notifications.to:}") String recipientAddress,
            @Value("${spring.mail.username:}") String senderAddress) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.recipientAddress = recipientAddress;
        this.senderAddress = senderAddress;
    }

    public void sendNotification(Contact contact) {
        if (!enabled) {
            return;
        }

        if (!StringUtils.hasText(recipientAddress)
                || !StringUtils.hasText(senderAddress)) {
            logger.error("Contact email notifications are enabled, but sender or recipient is not configured");
            return;
        }

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(senderAddress);
        email.setTo(recipientAddress);
        email.setReplyTo(contact.getEmail());
        email.setSubject("New portfolio contact submission");
        email.setText("""
                A new message was submitted through your portfolio contact form.

                Name: %s
                Email: %s

                Message:
                %s
                """.formatted(
                contact.getName(),
                contact.getEmail(),
                contact.getMessage()
        ));

        try {
            mailSender.send(email);
            logger.info("Contact notification email sent for submission {}", contact.getId());
        } catch (MailException | IllegalArgumentException exception) {
            // The contact is already stored. A mail-provider failure must not make
            // the visitor submit the same message again or lose the saved message.
            logger.error(
                    "Contact submission {} was saved, but its email notification could not be sent",
                    contact.getId(),
                    exception
            );
        }
    }
}
