/*
 * @ (#) OrderDeductionInfraRepository.java       1.0     9/4/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 9/4/2026
 */

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.TicketOrder;
import vn.tphcm.ddd.domain.repository.OrderDeductionRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Repository
@RequiredArgsConstructor
@Slf4j(topic = "ORDER-DEDUCTION-INFRASTRUCTURE")
public class OrderDeductionInfraRepositoryImpl implements OrderDeductionRepository {
    private static final String TABLE_PREFIX = "tbl_ticket_order_";
    private final EntityManager entityManager;
    private static final Pattern YEAR_MONTH = Pattern.compile("\\d{6}");

    @Override
    public void insertOrder(String yearMonth, TicketOrder ticketOrder) {
        ensureTableExists(yearMonth);

        String tableName = genTableName(yearMonth);

        String sql = "INSERT INTO " + tableName + " (id, user_id, ticket_id, order_number, quantity, order_status, total_amount, terminal_id, order_date, order_notes, updated_at, created_at) " +
                "VALUES (:id, :userId, :ticketId, :orderNumber, :quantity, :orderStatus, :totalAmount, :terminalId, :orderDate, :orderNotes, :updatedAt, :createdAt)";

        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());

        ticketOrder.setId(UuidCreator.getTimeOrderedEpoch().toString());
        ticketOrder.setOrderDate(now);
        ticketOrder.setCreatedAt(now);
        ticketOrder.setUpdatedAt(now);

        entityManager.createNativeQuery(sql)
                .setParameter("id", ticketOrder.getId())
                .setParameter("userId", ticketOrder.getUserId())
                .setParameter("ticketId", ticketOrder.getTicketId())
                .setParameter("orderNumber", ticketOrder.getOrderNumber())
                .setParameter("quantity", ticketOrder.getQuantity())
                .setParameter("orderStatus", ticketOrder.getOrderStatus())
                .setParameter("totalAmount", ticketOrder.getTotalAmount())
                .setParameter("terminalId", ticketOrder.getTerminalId())
                .setParameter("orderDate", ticketOrder.getOrderDate())
                .setParameter("orderNotes", ticketOrder.getOrderNotes())
                .setParameter("updatedAt", ticketOrder.getUpdatedAt())
                .setParameter("createdAt", ticketOrder.getCreatedAt())
                .executeUpdate();
    }

    @Override
    public List<Object[]> findAll(String yearMonth) {
        String tableName = genTableName(yearMonth);
        String sql = "SELECT * FROM " + tableName;
        return entityManager.createNativeQuery(sql).getResultList();
    }

    @Override
    public Object[] findByOrderNumber(String nTable, String orderNumber) {
        String tableName = genTableName(nTable);
        String sql = "SELECT * FROM " + tableName + " WHERE order_number = :orderNumber";
        List<Object[]> result = entityManager.createNativeQuery(sql).setParameter("orderNumber", orderNumber).getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<Object[]> findByDateRange(String yearMonth, LocalDateTime startDate, LocalDateTime endDate) {
        String tableName = genTableName(yearMonth);
        String sql = "SELECT * FROM " + tableName + " WHERE order_date BETWEEN :startDate AND :endDate";
        return entityManager.createNativeQuery(sql)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();

    }

    @Override
    public List<Object[]> findPage(String yearMonth, String lastId, int limit) {
        String tableName = genTableName(yearMonth);

        if (lastId == null || lastId.isBlank()) {
            String sql = "SELECT * FROM " + tableName + " ORDER BY id DESC LIMIT :limit";
            return entityManager.createNativeQuery(sql)
                    .setParameter("limit", limit)
                    .getResultList();
        }

        String sql = "SELECT * FROM " + tableName + " WHERE id < :lastId ORDER BY id DESC LIMIT :limit";

        return entityManager.createNativeQuery(sql)
                .setParameter("lastId", lastId)
                .setParameter("limit", limit)
                .getResultList();
    }

    @Override
    public boolean updateOrderStatus(String yearMonth, String orderNumber, int orderStatus) {
        String tableName = genTableName(yearMonth);

        String sql = "UPDATE " + tableName + " SET order_status = :orderStatus, updated_at = :updatedAt WHERE order_number = :orderNumber";

        int result = entityManager.createNativeQuery(sql)
                .setParameter("orderStatus", orderStatus)
                .setParameter("updatedAt", LocalDateTime.now(ZoneId.systemDefault()))
                .setParameter("orderNumber", orderNumber)
                .executeUpdate();
        return result > 0;
    }

    @Override
    public boolean compareAndSetOrderStatus(String yearMonth, String orderNumber, int expectedStatus, int newStatus) {
        String tableName = genTableName(yearMonth);

        String sql = "UPDATE " + tableName +
                " SET order_status = :newStatus, updated_at = :updatedAt" +
                " WHERE order_number = :orderNumber" +
                " AND order_status = :expectedStatus";

        int result = entityManager.createNativeQuery(sql)
                .setParameter("newStatus", newStatus)
                .setParameter("updatedAt", LocalDateTime.now(ZoneId.systemDefault()))
                .setParameter("orderNumber", orderNumber)
                .setParameter("expectedStatus", expectedStatus)
                .executeUpdate();

        return result > 0;
    }

    @Override
    public List<String> findExpiredPendingOrderNumbers(String yearMonth, LocalDateTime createdBefore, int limit) {
        String tableName = genTableName(yearMonth);

        if (!tableExists(tableName)) {
            return List.of();
        }

        String sql = "SELECT order_number FROM " + tableName +
                " WHERE order_status = 0" +
                " AND created_at < :createdBefore" +
                " ORDER BY created_at LIMIT :limit";

        return entityManager.createNativeQuery(sql)
                .setParameter("createdBefore", createdBefore)
                .setParameter("limit", limit)
                .getResultList();
    }

    @Override
    public List<Object[]> findTicketByCustomer(String yearMonth, String userId) {
        String tableName = genTableName(yearMonth);

        if (!tableExists(tableName)) {
            return List.of();
        }

        String sql = "SELECT * FROM " + tableName +
                " WHERE user_id = :userId";

        return entityManager.createNativeQuery(sql)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<Object[]> findDailyStats(String yearMonth) {
        String tableName = genTableName(yearMonth);

        if (!tableExists(tableName)) {
            return List.of();
        }

        String sql = "SELECT DAY(order_date), order_status, ticket_id, COUNT(*), SUM(quantity), SUM(total_amount)" +
                " FROM " + tableName +
                " GROUP BY DAY(order_date), order_status, ticket_id";

        return entityManager.createNativeQuery(sql).getResultList();
    }

    private String genTableName(String yearMonth) {
        if (yearMonth == null || !YEAR_MONTH.matcher(yearMonth).matches()) {
            throw new IllegalArgumentException("Invalid yearMonth");
        }

        return TABLE_PREFIX + yearMonth;
    }

    private boolean tableExists(String tableName) {
        Number count = (Number) entityManager.createNativeQuery(
                        "SELECT COUNT(*) FROM information_schema.tables " +
                                "WHERE table_schema = DATABASE() AND table_name = :tableName")
                .setParameter("tableName", tableName)
                .getSingleResult();
        return count.intValue() > 0;
    }


    private static final String CREATE_TABLE_TEMPLATE =
            "CREATE TABLE IF NOT EXISTS `%s` ( " +
                    "id VARCHAR(36) NOT NULL COMMENT 'Primary Key', " +
                    "user_id VARCHAR(36) NOT NULL COMMENT 'User Id', " +
                    "ticket_id VARCHAR(36) NOT NULL, " +
                    "order_number VARCHAR(54) NOT NULL COMMENT 'Order Number', " +
                    "quantity INT NOT NULL DEFAULT 1, " +
                    "order_status INT NOT NULL DEFAULT 0 COMMENT '0: Pending payment, 1: Paid, 2: Cancelled', " +
                    "total_amount DECIMAL(15, 2) NOT NULL COMMENT 'Total Amount', " +
                    "terminal_id VARCHAR(36) NOT NULL COMMENT 'Terminal Id', " +
                    "order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Order Date', " +
                    "order_notes VARCHAR(50) NOT NULL DEFAULT 'None' COMMENT 'Notes for order', " +
                    "updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp of the last update', " +
                    "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp', " +
                    "PRIMARY KEY (id), " +
                    "UNIQUE KEY uk_order_number (order_number), " +
                    "KEY idx_user_id (user_id), " +
                    "KEY idx_ticket_id (ticket_id), " +
                    "KEY idx_order_date (order_date), " +
                    "INDEX `idx_status_created` (order_status,created_at) " +
                    " ) ENGINE=InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci; ";

    private static final Map<String, Boolean> totalCreatedCache = new ConcurrentHashMap<>();

    private void ensureTableExists(String yearMonth) {
        String tableName = genTableName(yearMonth);

        if (totalCreatedCache.containsKey(tableName)) {
            return;
        }

        synchronized (totalCreatedCache) {
            if (totalCreatedCache.containsKey(tableName)) {
                return;
            }

            log.info("Checking and creating table {}", tableName);

            try {
                String sql = String.format(CREATE_TABLE_TEMPLATE, tableName);
                entityManager.createNativeQuery(sql).executeUpdate();

                totalCreatedCache.put(tableName, true);
            } catch (Exception e) {
                log.error("Error creating table {}", tableName, e);
            }
        }
    }
}
