/*
 * @ (#) NewsletterSubscriberInfraRepository.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.NewsletterSubscriber;
import vn.tphcm.ddd.domain.repository.NewsletterSubscriberRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.NewsletterSubscriberJPAMapper;

@Repository
@RequiredArgsConstructor
public class NewsletterSubscriberInfraRepository implements NewsletterSubscriberRepository {
    private final NewsletterSubscriberJPAMapper newsletterSubscriberJPAMapper;

    @Override
    public boolean existsByEmail(String email) {
        return newsletterSubscriberJPAMapper.existsByEmail(email);
    }

    @Override
    public NewsletterSubscriber save(NewsletterSubscriber subscriber) {
        return newsletterSubscriberJPAMapper.save(subscriber);
    }
}
