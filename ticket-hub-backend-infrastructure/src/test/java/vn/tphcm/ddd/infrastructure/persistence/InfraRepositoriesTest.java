package vn.tphcm.ddd.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;
import vn.tphcm.ddd.infrastructure.persistence.mapper.IdempotencyKeyJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.mapper.OrderQueueJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.mapper.PaymentTransactionJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.mapper.RoleJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.mapper.TicketOrderJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.mapper.UserJPAMapper;
import vn.tphcm.ddd.infrastructure.persistence.repository.IdempotencyKeyInfraRepositoryImpl;
import vn.tphcm.ddd.infrastructure.persistence.repository.OrderQueueInfraRepositoryImpl;
import vn.tphcm.ddd.infrastructure.persistence.repository.PaymentTransactionRepositoryImpl;
import vn.tphcm.ddd.infrastructure.persistence.repository.RoleInfraRepositoryImpl;
import vn.tphcm.ddd.infrastructure.persistence.repository.TicketOrderInfraRepositoryImpl;
import vn.tphcm.ddd.infrastructure.persistence.repository.UserInfraRepostioryImpl;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Các repository chuyển số dòng bị ảnh hưởng thành true/false; nơi gọi dựa vào đó để chống xử lý trùng
 * và chống bán vượt. Câu SQL thật cần MySQL nên không nằm trong unit test.
 */
class InfraRepositoriesTest {

    @Test
    void idempotencyKey_firstInsertWins_duplicateIsRejected() {
        IdempotencyKeyJPAMapper mapper = mock(IdempotencyKeyJPAMapper.class);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        // INSERT IGNORE: lần đầu chèn 1 dòng, gặp khóa trùng thì 0 dòng
        when(mapper.insertIgnore(eq("tok"), any(LocalDateTime.class), eq(expiresAt))).thenReturn(1, 0);
        IdempotencyKeyInfraRepositoryImpl repo = new IdempotencyKeyInfraRepositoryImpl(mapper);

        assertTrue(repo.tryInsert("tok", expiresAt));
        assertFalse(repo.tryInsert("tok", expiresAt));
    }

    @Test
    void decreaseStockCAS_noRowUpdated_meansStockChangedOrSoldOut() {
        TicketOrderJPAMapper mapper = mock(TicketOrderJPAMapper.class);
        when(mapper.decreaseStockCAS("t1", 10, 2)).thenReturn(1, 0);
        TicketOrderInfraRepositoryImpl repo = new TicketOrderInfraRepositoryImpl(mapper);

        assertTrue(repo.decreaseStockCAS("t1", 10, 2));
        assertFalse(repo.decreaseStockCAS("t1", 10, 2));
    }

    @Test
    void increaseAndDecreaseStock_reportWhetherARowChanged() {
        TicketOrderJPAMapper mapper = mock(TicketOrderJPAMapper.class);
        when(mapper.decreaseStock("t1", 2)).thenReturn(0);
        when(mapper.increaseStock("t1", 2)).thenReturn(1);
        TicketOrderInfraRepositoryImpl repo = new TicketOrderInfraRepositoryImpl(mapper);

        assertFalse(repo.decreaseStock("t1", 2));
        assertTrue(repo.increaseStock("t1", 2));
    }

    @Test
    void paymentUpdateStatus_trueOnlyWhenARowChanged() {
        PaymentTransactionJPAMapper mapper = mock(PaymentTransactionJPAMapper.class);
        when(mapper.updateStatus("p1", 2, "gw", "url")).thenReturn(1);
        PaymentTransactionRepositoryImpl repo = new PaymentTransactionRepositoryImpl(mapper);

        assertTrue(repo.updateStatus("p1", 2, "gw", "url"));
        assertFalse(repo.updateStatus("missing", 2, "gw", "url"));
    }

    @Test
    void findStuckInProgress_queriesInProgressPaymentsOldestFirstWithLimit() {
        PaymentTransactionJPAMapper mapper = mock(PaymentTransactionJPAMapper.class);
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(16);

        new PaymentTransactionRepositoryImpl(mapper).findStuckInProgress(cutoff, 50);

        // 1 = đang chờ thanh toán (IN_PROGRESS)
        verify(mapper).findByPaymentStatusAndCreatedAtBeforeOrderByCreatedAt(1, cutoff, Limit.of(50));
    }

    @Test
    void orderQueueUpdateStatus_falseWhenTokenDoesNotExist() {
        OrderQueueJPAMapper mapper = mock(OrderQueueJPAMapper.class);
        when(mapper.updateStatusByToken("MQ-1", 1, "OKS-1", null)).thenReturn(1);
        OrderQueueInfraRepositoryImpl repo = new OrderQueueInfraRepositoryImpl(mapper);

        assertTrue(repo.updateStatus("MQ-1", 1, "OKS-1", null));
        assertFalse(repo.updateStatus("MQ-404", 1, "OKS-1", null));
    }

    @Test
    void userAndRoleLookups_returnNullWhenMissing() {
        UserJPAMapper users = mock(UserJPAMapper.class);
        when(users.findById(any())).thenReturn(Optional.empty());
        when(users.findByEmail(any())).thenReturn(Optional.empty());
        when(users.findByUsernameOrEmailOrPhoneNumber(any(), any(), any())).thenReturn(Optional.empty());
        RoleJPAMapper roles = mock(RoleJPAMapper.class);
        when(roles.findByKey(any())).thenReturn(Optional.empty());

        UserInfraRepostioryImpl userRepo = new UserInfraRepostioryImpl(users);
        assertNull(userRepo.findById("u1"));
        assertNull(userRepo.findByEmail("a@x.com"));
        assertNull(userRepo.findByUsernameOrEmailOrPhone("a", "a", "a"));
        assertNull(new RoleInfraRepositoryImpl(roles).findByKey("ADMIN"));
    }
}
