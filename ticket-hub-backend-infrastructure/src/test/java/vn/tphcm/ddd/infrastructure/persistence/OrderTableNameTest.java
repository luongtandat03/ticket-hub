package vn.tphcm.ddd.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import vn.tphcm.ddd.infrastructure.persistence.repository.OrderDeductionInfraRepositoryImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Bảng đơn chia theo tháng (tbl_ticket_order_yyyyMM). Tên bảng không bind tham số được nên bị ghép thẳng vào SQL:
 * yearMonth đến từ request (nTable của /order/list, /order/list/page, /order/{start}/{end}, /export)
 * phải được kiểm tra trước khi dùng.
 */
class OrderTableNameTest {

    @Test
    void findAll_validMonth_readsThatMonthsTable() {
        EntityManager em = mock(EntityManager.class);
        Query query = mock(Query.class);
        when(em.createNativeQuery(anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        new OrderDeductionInfraRepositoryImpl(em).findAll("202610");

        verify(em).createNativeQuery("SELECT * FROM tbl_ticket_order_202610");
    }

    @Test
    void findAll_injectedTableName_isRejectedWithoutTouchingTheDatabase() {
        EntityManager em = mock(EntityManager.class);

        assertThrows(IllegalArgumentException.class, () -> new OrderDeductionInfraRepositoryImpl(em)
                .findAll("202610 UNION SELECT id, username, password FROM tbl_user"));

        verifyNoInteractions(em);
    }
}
