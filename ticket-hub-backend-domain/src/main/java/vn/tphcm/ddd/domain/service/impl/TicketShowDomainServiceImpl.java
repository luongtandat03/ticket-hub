/*
 * @ (#) TicketShowDomainServiceImpl.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.domain.model.TicketShow;
import vn.tphcm.ddd.domain.repository.TicketShowRepository;
import vn.tphcm.ddd.domain.service.TicketShowDomainService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketShowDomainServiceImpl implements TicketShowDomainService {
    private final TicketShowRepository ticketShowRepository;

    @Override
    public TicketShow save(TicketShow show) {
        return ticketShowRepository.save(show);
    }

    @Override
    public TicketShow findById(String id) {
        return ticketShowRepository.findById(id);
    }

    @Override
    public List<TicketShow> findByTicketId(String ticketId) {
        return ticketShowRepository.findByTicketId(ticketId);
    }
}
