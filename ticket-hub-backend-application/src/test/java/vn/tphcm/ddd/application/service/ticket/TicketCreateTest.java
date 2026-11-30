package vn.tphcm.ddd.application.service.ticket;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.mapper.TicketMapper;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.ticket.cache.TicketAppCacheService;
import vn.tphcm.ddd.application.service.ticket.impl.TicketAppServiceImpl;
import vn.tphcm.ddd.application.util.UploadImageUtil;
import vn.tphcm.ddd.domain.model.Ticket;
import vn.tphcm.ddd.domain.service.TicketDomainService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TicketCreateTest {
    private static final LocalDateTime START = LocalDateTime.of(2027, 10, 17, 19, 0);
    private static final LocalDateTime END = START.plusDays(2);
    private static final String IMAGE_URL = "https://tickethub-images.s3.ap-southeast-1.amazonaws.com/tickets/adele.jpg";

    private final TicketAppCacheService cache = mock(TicketAppCacheService.class);
    private final TicketDomainService domain = mock(TicketDomainService.class);
    private final TicketMapper mapper = mock(TicketMapper.class);
    private final UploadImageUtil uploader = mock(UploadImageUtil.class);
    /**
     * A real TransactionTemplate, so the callback runs and commit/rollback go to
     * this mock.
     */
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private final TicketAppServiceImpl service = new TicketAppServiceImpl(cache, domain, mapper, uploader,
            new TransactionTemplate(transactions), mock(TicketOrderAppService.class), mock(TokenAppService.class));
    private final InputStream image = new ByteArrayInputStream(new byte[] { 1, 2, 3 });

    private TicketResponse create() {
        return service.createTicket("Adele Live", "Best of", "Adele", "London", START, END, image, 3, "image/jpeg");
    }

    @Test
    void validTicket_isSavedActiveWithUploadedImage_andListCacheEvicted() {
        TicketResponse response = new TicketResponse();
        when(uploader.uploadImage(same(image), eq(3L), eq("image/jpeg"))).thenReturn(IMAGE_URL);
        when(domain.save(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));
        when(mapper.toResponse(any(Ticket.class))).thenReturn(response);

        assertSame(response, create());

        ArgumentCaptor<Ticket> saved = ArgumentCaptor.forClass(Ticket.class);
        verify(domain).save(saved.capture());
        Ticket ticket = saved.getValue();
        assertEquals("Adele Live", ticket.getName());
        assertEquals("Best of", ticket.getDescription());
        assertEquals("Adele", ticket.getArtist());
        assertEquals("London", ticket.getCity());
        assertEquals(START, ticket.getStartTime());
        assertEquals(END, ticket.getEndTime());
        assertEquals(1, ticket.getStatus());
        assertEquals(IMAGE_URL, ticket.getImageUrl());
        verify(cache).evictTicketsByStatus(1);
        verify(transactions).commit(any());
        verify(uploader, never()).delete(any());
    }

    @Test
    void endNotAfterStartOrMissingTime_isRejectedBeforeUploading() {
        assertThrows(InvalidInputException.class,
                () -> service.createTicket("n", null, "a", "c", START, START, image, 3, "image/jpeg"));
        assertThrows(InvalidInputException.class,
                () -> service.createTicket("n", null, "a", "c", END, START, image, 3, "image/jpeg"));
        assertThrows(InvalidInputException.class,
                () -> service.createTicket("n", null, "a", "c", null, END, image, 3, "image/jpeg"));

        verifyNoInteractions(uploader, domain, cache, transactions);
    }

    @Test
    void failedSave_deletesTheUploadedImage_andRethrows() {
        RuntimeException dbDown = new RuntimeException("DB down");
        when(uploader.uploadImage(any(), anyLong(), any())).thenReturn(IMAGE_URL);
        when(domain.save(any(Ticket.class))).thenThrow(dbDown);

        assertSame(dbDown, assertThrows(RuntimeException.class, this::create));

        verify(uploader).delete(IMAGE_URL);
        verifyNoInteractions(cache);
    }

    @Test
    void failedCleanup_stillReportsTheOriginalError() {
        RuntimeException dbDown = new RuntimeException("DB down");
        when(uploader.uploadImage(any(), anyLong(), any())).thenReturn(IMAGE_URL);
        when(domain.save(any(Ticket.class))).thenThrow(dbDown);
        doThrow(new RuntimeException("S3 down")).when(uploader).delete(any());

        assertSame(dbDown, assertThrows(RuntimeException.class, this::create));
    }

    @Test
    void rejectedImage_savesNothing() {
        when(uploader.uploadImage(any(), anyLong(), any())).thenThrow(new InvalidInputException("bad image"));

        assertThrows(InvalidInputException.class,
                () -> service.createTicket("n", null, "a", "c", START, END, image, 3, "text/html"));

        verifyNoInteractions(domain, cache);
    }

    /**
     * save() only queues the INSERT; JPA sends it when the transaction commits,
     * after the try/catch in createTicket.
     */
    @Test
    void failedCommit_deletesTheUploadedImage_andKeepsTheCache() {
        RuntimeException commitFailed = new RuntimeException("connection lost on commit");
        when(uploader.uploadImage(any(), anyLong(), any())).thenReturn(IMAGE_URL);
        when(domain.save(any(Ticket.class))).thenAnswer(call -> call.getArgument(0));
        doThrow(commitFailed).when(transactions).commit(any());

        assertSame(commitFailed, assertThrows(RuntimeException.class, this::create));

        verify(uploader).delete(IMAGE_URL);
        verifyNoInteractions(cache);
    }
}
