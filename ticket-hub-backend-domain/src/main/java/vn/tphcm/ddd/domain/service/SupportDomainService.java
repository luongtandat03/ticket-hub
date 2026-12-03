/*
 * @ (#) SupportDomainService.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;

import vn.tphcm.ddd.domain.model.Contact;
import vn.tphcm.ddd.domain.model.NewsletterSubscriber;

/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */
public interface SupportDomainService {
    Contact saveContactMessage(Contact message);
    boolean isSubscribed(String email);
    NewsletterSubscriber saveSubscriber(NewsletterSubscriber subscriber);

}
