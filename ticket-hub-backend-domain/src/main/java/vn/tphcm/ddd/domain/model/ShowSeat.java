/*
 * @ (#) ShowSeat.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.model;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "tbl_show_seat")
public class ShowSeat extends AbstractEntity<String> {
    private String showId;

    private String ticketItemId;

    private String section;

    private String rowLabel;

    private int seatNumber;

    private int status;

    private String holdId;

    private String heldBy;

    private LocalDateTime heldUntil;

    private String orderNumber;

}
