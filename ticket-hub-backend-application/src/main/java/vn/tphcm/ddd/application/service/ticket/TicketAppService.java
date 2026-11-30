/*
 * @ (#) TicketAppService.java       1.0     9/15/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.ticket;

/*
 * @author: Luong Tan Dat
 * @date: 9/15/2026
 */

import vn.tphcm.ddd.application.dto.response.SingerResponse;
import vn.tphcm.ddd.application.dto.response.TicketListResponse;
import vn.tphcm.ddd.application.dto.response.TicketOrderResponse;
import vn.tphcm.ddd.application.dto.response.TicketResponse;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

public interface TicketAppService {
    TicketResponse createTicket(String name, String description, String artist, String city, LocalDateTime startTime, LocalDateTime endTime, InputStream content, long size, String contentType);

    TicketResponse getTicketById(String ticketId);

    TicketListResponse getTicketsByStatus(Integer status, Long version);

    byte[] qrCode(String jwt, String orderNumber);

    TicketOrderResponse verify(String code);

    List<SingerResponse> listSingers(String q);
}
