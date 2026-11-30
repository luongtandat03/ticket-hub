/*
 * @ (#) Review.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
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
@Table(name = "tbl_review")
public class Review extends AbstractEntity<String> {
    private String userId;

    private String name;

    private String email;

    private int rating;

    private String comment;

    private int status;
}
