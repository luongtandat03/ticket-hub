/*
 * @ (#) TicketShowInfraRepositoryImpl.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.TicketShow;
import vn.tphcm.ddd.domain.repository.TicketShowRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.TicketShowJPAMapper;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class TicketShowInfraRepositoryImpl implements TicketShowRepository {
    private final TicketShowJPAMapper ticketShowJPAMapper;

    @Override
    public TicketShow save(TicketShow show) {
        return ticketShowJPAMapper.save(show);
    }

    @Override
    public TicketShow findById(String id) {
        return ticketShowJPAMapper.findById(id).orElse(null);
    }

    @Override
    public List<TicketShow> findByTicketId(String ticketId) {
        return ticketShowJPAMapper.findByTicketIdOrderByStartTimeAsc(ticketId);
    }
}
