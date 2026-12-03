/*
 * @ (#) SupportAppServiceImpl.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.support.impl;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.application.service.support.SupportAppService;
import vn.tphcm.ddd.domain.model.Contact;
import vn.tphcm.ddd.domain.model.NewsletterSubscriber;
import vn.tphcm.ddd.domain.service.SupportDomainService;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SupportAppServiceImpl implements SupportAppService {
     private final SupportDomainService supportDomainService;

    @Override
    @Transactional
    public void sendContactMessage(String name, String email, String phone, String message) {
        supportDomainService.saveContactMessage(Contact.builder()
                .name(name.trim())
                .email(email.trim())
                .phone(phone == null || phone.isBlank() ? null : phone.trim())
                .message(message.trim())
                .build());
    }

    @Override
    @Transactional
    public void subscribe(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (!supportDomainService.isSubscribed(normalized)) {
            supportDomainService.saveSubscriber(NewsletterSubscriber.builder().email(normalized).build());
        }
    }
}
