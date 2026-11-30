package vn.tphcm.ddd.application.service.ticket;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.response.TicketDetailResponse;
import vn.tphcm.ddd.application.dto.response.TicketListResponse;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.application.mapper.TicketMapper;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.ticket.cache.TicketAppCacheService;
import vn.tphcm.ddd.application.service.ticket.cache.TicketDetailCacheService;
import vn.tphcm.ddd.application.service.ticket.impl.TicketAppServiceImpl;
import vn.tphcm.ddd.application.service.ticket.impl.TicketDetailAppServiceImpl;
import vn.tphcm.ddd.application.util.UploadImageUtil;
import vn.tphcm.ddd.domain.model.Ticket;
import vn.tphcm.ddd.domain.service.TicketDomainService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketAppServicesTest {

    // ---------------- TicketAppServiceImpl ----------------

    /** The order and token collaborators only serve QR codes, not the lookups below. */
    private static TicketAppServiceImpl ticketService(TicketAppCacheService cache, TicketDomainService domain, TicketMapper mapper) {
        return new TicketAppServiceImpl(cache, domain, mapper, mock(UploadImageUtil.class), mock(TransactionTemplate.class),
                mock(TicketOrderAppService.class), mock(TokenAppService.class));
    }

    @Test
    void getTicketById_mapsDomainTicketToResponse() {
        TicketAppCacheService cache = mock(TicketAppCacheService.class);
        TicketDomainService domain = mock(TicketDomainService.class);
        TicketMapper mapper = mock(TicketMapper.class);
        TicketAppServiceImpl service = ticketService(cache, domain, mapper);

        Ticket ticket = new Ticket();
        TicketResponse response = new TicketResponse();
        when(domain.getTicketById("t1")).thenReturn(ticket);
        when(mapper.toResponse(ticket)).thenReturn(response);

        assertSame(response, service.getTicketById("t1"));
    }

    @Test
    void getTicketById_unknownTicket_mapperReceivesNull() {
        TicketAppCacheService cache = mock(TicketAppCacheService.class);
        TicketDomainService domain = mock(TicketDomainService.class);
        TicketMapper mapper = mock(TicketMapper.class);
        TicketAppServiceImpl service = ticketService(cache, domain, mapper);

        when(domain.getTicketById("none")).thenReturn(null);
        when(mapper.toResponse(null)).thenReturn(null);

        assertNull(service.getTicketById("none"));
    }

    @Test
    void getTicketsByStatus_delegatesToCacheService() {
        TicketAppCacheService cache = mock(TicketAppCacheService.class);
        TicketAppServiceImpl service = ticketService(cache, mock(TicketDomainService.class), mock(TicketMapper.class));
        TicketListResponse list = new TicketListResponse(List.of(new TicketResponse()), 1231231313L);
        when(cache.getTicketsByStatus(1, 1231231313L)).thenReturn(list);

        assertSame(list, service.getTicketsByStatus(1, 1231231313L));
    }

    // ---------------- TicketDetailAppServiceImpl ----------------

    @Test
    void getTicketDetail_delegatesToCacheService() {
        TicketDetailCacheService cache = mock(TicketDetailCacheService.class);
        TicketDetailAppServiceImpl service = new TicketDetailAppServiceImpl(cache);
        TicketDetailResponse detail = new TicketDetailResponse();
        when(cache.getTicketDetail("t1", 3L)).thenReturn(detail);

        assertSame(detail, service.getTicketDetail("t1", 3L));
    }

    @Test
    void orderTicketByUser_returnsCacheDecision() {
        TicketDetailCacheService cache = mock(TicketDetailCacheService.class);
        TicketDetailAppServiceImpl service = new TicketDetailAppServiceImpl(cache);
        when(cache.orderTicketByUser("t1")).thenReturn(true);
        when(cache.orderTicketByUser("t2")).thenReturn(false);

        assertTrue(service.orderTicketByUser("t1"));
        assertFalse(service.orderTicketByUser("t2"));
    }
}
