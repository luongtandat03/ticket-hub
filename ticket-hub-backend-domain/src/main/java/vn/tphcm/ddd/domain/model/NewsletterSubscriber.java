/*
 * @ (#) NewsletterSubscriber.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tbl_newsletter_subscriber")
public class NewsletterSubscriber extends AbstractEntity<String> {
    private String email;
}
