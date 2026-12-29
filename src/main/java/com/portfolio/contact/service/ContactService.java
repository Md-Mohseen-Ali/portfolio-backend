package com.portfolio.contact.service;

import com.portfolio.contact.dto.ContactRequest;
import com.portfolio.contact.dto.ContactResponse;
import com.portfolio.contact.model.Contact;
import com.portfolio.contact.repository.ContactRepository;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final ContactNotificationService notificationService;

    public ContactService(
            ContactRepository contactRepository,
            ContactNotificationService notificationService) {
        this.contactRepository = contactRepository;
        this.notificationService = notificationService;
    }

    public ContactResponse save(ContactRequest request) {
        Contact contact = new Contact();
        contact.setName(request.name().trim());
        contact.setEmail(request.email().trim());
        contact.setMessage(request.message().trim());

        Contact savedContact = contactRepository.save(contact);
        notificationService.sendNotification(savedContact);

        return new ContactResponse("Your message has been received.");
    }
}
