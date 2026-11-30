/*
 * @ (#) TicketShowJPAMapper.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import vn.tphcm.ddd.domain.model.TicketShow;

import java.util.List;

public interface TicketShowJPAMapper extends JpaRepository<TicketShow, String> {
    List<TicketShow> findByTicketIdOrderByStartTimeAsc(String ticketId);

}
