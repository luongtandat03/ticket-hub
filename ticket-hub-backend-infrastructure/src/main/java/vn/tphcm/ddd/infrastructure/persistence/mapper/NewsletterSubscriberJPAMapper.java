/*
 * @ (#) NewsletterSubscriberJPAMapper.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.tphcm.ddd.domain.model.NewsletterSubscriber;

/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */
public interface NewsletterSubscriberJPAMapper extends JpaRepository<NewsletterSubscriber, String> {
    boolean existsByEmail(String email);
}
