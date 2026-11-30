/*
 * @ (#) TicketShowRepository.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import vn.tphcm.ddd.domain.model.TicketShow;

import java.util.List;

public interface TicketShowRepository {
    TicketShow save(TicketShow show);

    TicketShow findById(String id);

    List<TicketShow> findByTicketId(String ticketId);
}
