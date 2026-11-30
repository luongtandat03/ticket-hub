package vn.tphcm.ddd.application.service.excel;

import com.alibaba.excel.EasyExcelFactory;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import vn.tphcm.ddd.application.dto.response.TicketOrderResponse;
import vn.tphcm.ddd.application.service.excel.impl.ExportExcelServiceImpl;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;
import vn.tphcm.ddd.infrastructure.mq.KafkaEventProducer;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Đổi dòng DB sang đơn hàng là việc của TicketOrderAppService (có test riêng); ở đây chỉ kiểm file Excel. */
class ExportExcelServiceImplTest {

    private final TicketOrderAppService orders = mock(TicketOrderAppService.class);
    // Redis, Kafka and S3 only serve the background export job, not the direct download tested here
    private final ExportExcelService service = new ExportExcelServiceImpl(orders, mock(RedisInfrastructureService.class),
            mock(KafkaEventProducer.class), mock(ImageStorageService.class));
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    /** Đọc lại file vừa xuất, tính cả dòng tiêu đề (dòng 0). */
    private List<Map<Integer, String>> exportedRows() {
        return EasyExcelFactory.read(new ByteArrayInputStream(response.getContentAsByteArray()))
                .headRowNumber(0).sheet().doReadSync();
    }

    private static int columnOf(Map<Integer, String> header, String name) {
        return header.entrySet().stream().filter(e -> name.equals(e.getValue()))
                .map(Map.Entry::getKey).findFirst().orElseThrow(() -> new AssertionError("Thiếu cột " + name));
    }

    @Test
    void exportData_sendsAnXlsxAttachment() throws Exception {
        when(orders.findAll("202610")).thenReturn(List.of());

        service.exportData(response, "202610");

        assertTrue(response.getContentType()
                .startsWith("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        assertTrue(response.getHeader("Content-Disposition").matches("attachment;filename\\*=utf-8''data-\\d+\\.xlsx"));
        // xlsx là file zip nên luôn bắt đầu bằng "PK"
        assertEquals("PK", new String(response.getContentAsByteArray(), 0, 2, StandardCharsets.US_ASCII));
    }

    @Test
    void exportData_noOrders_writesOnlyTheHeaderRow() throws Exception {
        when(orders.findAll("202610")).thenReturn(List.of());

        service.exportData(response, "202610");

        List<Map<Integer, String>> rows = exportedRows();
        assertEquals(1, rows.size());
        columnOf(rows.get(0), "orderNumber");
    }

    @Test
    void exportData_writesEachOrderUnderTheRightColumn() throws Exception {
        LocalDateTime createdAt = LocalDateTime.of(2026, 10, 19, 20, 0);
        TicketOrderResponse order = new TicketOrderResponse("o1", "u1", "t1", "OKS-1", 2, 1,
                new BigDecimal("200000.00"), "term-1", createdAt, "None", createdAt, createdAt.plusMinutes(5));
        when(orders.findAll("202610")).thenReturn(List.of(order));

        service.exportData(response, "202610");

        List<Map<Integer, String>> rows = exportedRows();
        assertEquals(2, rows.size());
        Map<Integer, String> header = rows.get(0);
        Map<Integer, String> data = rows.get(1);
        assertEquals("OKS-1", data.get(columnOf(header, "orderNumber")));
        assertEquals("t1", data.get(columnOf(header, "ticketId")));
        assertEquals("u1", data.get(columnOf(header, "userId")));
    }
}
