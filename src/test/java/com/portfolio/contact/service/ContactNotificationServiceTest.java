package com.portfolio.contact.service;

import com.portfolio.contact.model.Contact;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class ContactNotificationServiceTest {

    @Test
    void sendsNotificationToConfiguredInboxAndUsesSenderAsReplyTo() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        ContactNotificationService service = new ContactNotificationService(
                mailSender, true, "owner@example.com", "sender@example.com");
        Contact contact = createContact();

        service.sendNotification(contact);

        org.mockito.ArgumentCaptor<SimpleMailMessage> captor =
                org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage sentEmail = captor.getValue();
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                new String[]{"owner@example.com"}, sentEmail.getTo());
        org.junit.jupiter.api.Assertions.assertEquals(
                "sender@example.com", sentEmail.getFrom());
        org.junit.jupiter.api.Assertions.assertEquals(
                "visitor@example.com", sentEmail.getReplyTo());
        org.junit.jupiter.api.Assertions.assertTrue(
                sentEmail.getText().contains("I would like to discuss a role."));
    }

    @Test
    void doesNotSendWhenNotificationsAreDisabled() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        ContactNotificationService service = new ContactNotificationService(
                mailSender, false, "owner@example.com", "sender@example.com");

        service.sendNotification(createContact());

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void mailProviderFailureDoesNotThrowAfterContactWasSaved() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        doThrow(new MailSendException("Provider unavailable"))
                .when(mailSender).send(any(SimpleMailMessage.class));
        ContactNotificationService service = new ContactNotificationService(
                mailSender, true, "owner@example.com", "sender@example.com");

        assertDoesNotThrow(() -> service.sendNotification(createContact()));
    }

    private Contact createContact() {
        Contact contact = new Contact();
        contact.setName("Visitor");
        contact.setEmail("visitor@example.com");
        contact.setMessage("I would like to discuss a role.");
        return contact;
    }
}
