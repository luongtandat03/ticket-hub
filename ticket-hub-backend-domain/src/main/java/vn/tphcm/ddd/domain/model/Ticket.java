/*
 * @ (#) Ticket.java       1.0     8/6/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 8/6/2026
 */

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_ticket")
public class Ticket extends AbstractEntity<String>{
    private String name;

    private String description;

    private String artist;

    private String city;

    private String imageUrl;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Formula("(select min(case when i.price_flash > 0 then i.price_flash else i.price_original end) from tbl_ticket_item i where i.activity_id = id)")
    private BigDecimal minPrice;

    @Formula("(select min(i.sale_start_time) from tbl_ticket_item i where i.activity_id = id)")
    private LocalDateTime saleStartTime;

     @Formula("(select max(i.sale_end_time) from tbl_ticket_item i where i.activity_id = id)")
    private LocalDateTime saleEndTime;

    private int status;
}
