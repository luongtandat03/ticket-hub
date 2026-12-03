/*
 * @ (#) Contact.java       1.0     12/3/2026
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
@Entity
@Table(name = "tbl_contact_message")
@Builder
public class Contact extends AbstractEntity<String> {
    private String name;
    private String email;
    private String phone;
    private String message;
}
