package com.portfolio.contact.service;

import com.portfolio.contact.dto.ContactRequest;
import com.portfolio.contact.dto.ContactResponse;
import com.portfolio.contact.model.Contact;
import com.portfolio.contact.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Transactional
    public ContactResponse save(ContactRequest request) {
        Contact contact = new Contact();
        contact.setName(request.name().trim());
        contact.setEmail(request.email().trim());
        contact.setMessage(request.message().trim());

        contactRepository.save(contact);
        return new ContactResponse("Your message has been received.");
    }
}
