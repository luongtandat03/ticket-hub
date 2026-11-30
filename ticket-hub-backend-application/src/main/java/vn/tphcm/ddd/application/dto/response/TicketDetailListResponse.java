/*
 * @ (#) TicketDetailListResponse.java       1.0     10/28/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 10/28/2026
 */

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDetailListResponse {
    private List<TicketDetailResponse> ticketDetailList;
    private Long version;
}
