/*
 * @ (#) NewsletterSubscriberRepository.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.repository;

import vn.tphcm.ddd.domain.model.NewsletterSubscriber;

/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */
public interface NewsletterSubscriberRepository {
    boolean existsByEmail(String email);
    NewsletterSubscriber save(NewsletterSubscriber subscriber);
}
