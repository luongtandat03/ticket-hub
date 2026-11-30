/*
 * @ (#) TicketShowDomainService.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;

import vn.tphcm.ddd.domain.model.TicketShow;

import java.util.List;

/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */
public interface TicketShowDomainService {
    TicketShow save(TicketShow show);

    TicketShow findById(String id);

    List<TicketShow> findByTicketId(String ticketId);
}
