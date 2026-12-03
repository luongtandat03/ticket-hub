/*
 * @ (#) SupportDomainServiceImpl.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service.impl;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.domain.model.Contact;
import vn.tphcm.ddd.domain.model.NewsletterSubscriber;
import vn.tphcm.ddd.domain.repository.ContactRepository;
import vn.tphcm.ddd.domain.repository.NewsletterSubscriberRepository;
import vn.tphcm.ddd.domain.service.SupportDomainService;

@Service
@RequiredArgsConstructor
public class SupportDomainServiceImpl implements SupportDomainService {
    private final ContactRepository contactRepository;
    private final NewsletterSubscriberRepository newsletterSubscriberRepository;

    @Override
    public Contact saveContactMessage(Contact message) {
         return contactRepository.save(message);
    }

    @Override
    public boolean isSubscribed(String email) {
        return newsletterSubscriberRepository.existsByEmail(email);
    }

    @Override
    public NewsletterSubscriber saveSubscriber(NewsletterSubscriber subscriber) {
        return newsletterSubscriberRepository.save(subscriber);
    }
}
