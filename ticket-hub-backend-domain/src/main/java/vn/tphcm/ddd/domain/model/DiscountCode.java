/*
 * @ (#) DiscountCode.java       1.0     11/26/2026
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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_discount_code")
public class DiscountCode extends AbstractEntity<String> {
    private String code;

    private int percentOff;

    private Integer maxUses;

    private int usedCount;

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    private boolean active;
}
