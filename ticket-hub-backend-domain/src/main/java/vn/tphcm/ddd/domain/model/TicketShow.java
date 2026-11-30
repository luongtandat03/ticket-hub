/*
 * @ (#) TicketShow.java       1.0     11/19/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 11/19/2026
 */

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tbl_ticket_show")
public class TicketShow extends AbstractEntity<String> {
    @Column(name = "ticket_id", nullable = false)
    private String ticketId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    private int status;
}
