package vn.tphcm.ddd.infrastructure.mq;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import vn.tphcm.ddd.infrastructure.config.kafka.KafkaTopicConfig;
import vn.tphcm.ddd.infrastructure.mq.email.EmailMQMessage;
import vn.tphcm.ddd.infrastructure.mq.email.KafkaEmailProducer;
import vn.tphcm.ddd.infrastructure.mq.order.KafkaOrderProducer;
import vn.tphcm.ddd.infrastructure.mq.order.OrderCancelMQMessage;
import vn.tphcm.ddd.infrastructure.mq.order.PlaceOrderMQMessage;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class KafkaProducersTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, PlaceOrderMQMessage> orderTemplate = mock(KafkaTemplate.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, OrderCancelMQMessage> cancelTemplate = mock(KafkaTemplate.class);
    private final KafkaOrderProducer producer = new KafkaOrderProducer(orderTemplate, cancelTemplate);

    private final PlaceOrderMQMessage order = new PlaceOrderMQMessage("tok", "t1", 2, "u1", 5000L, 1L);
    private final OrderCancelMQMessage cancel =
            new OrderCancelMQMessage("OKS-SGN-1-abc", "202610", "t1", 2, LocalDateTime.now());

    @Test
    void sendAsync_usesOrderTopicKeyedByToken() {
        when(orderTemplate.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());

        producer.sendAsync(order);

        verify(orderTemplate).send(KafkaTopicConfig.ORDER_PLACE_TOPIC, "tok", order);
    }

    @Test
    void sendAndAwaitAck_usesOrderTopicAndWaitsForBroker() throws Exception {
        when(orderTemplate.send(KafkaTopicConfig.ORDER_PLACE_TOPIC, order)).thenReturn(CompletableFuture.completedFuture(null));

        producer.sendAndAwaitAck(order);

        verify(orderTemplate).send(KafkaTopicConfig.ORDER_PLACE_TOPIC, order);
    }

    @Test
    void sendCancelMessage_targetsCancelTopic() throws Exception {
        // Gửi nhầm sang topic đặt vé thì consumer đặt vé sẽ đọc lệnh huỷ như một đơn mới
        when(cancelTemplate.send(KafkaTopicConfig.ORDER_CANCEL_TOPIC, cancel)).thenReturn(CompletableFuture.completedFuture(null));

        producer.sendCancelMessage(cancel);

        verify(cancelTemplate).send(KafkaTopicConfig.ORDER_CANCEL_TOPIC, cancel);
        verifyNoInteractions(orderTemplate);
    }

    @Test
    void sendCancelMessage_brokerRejects_errorReachesCaller() {
        // OrderTimeoutWorker dựa vào exception này để đặt lại lịch huỷ cho đơn
        when(cancelTemplate.send(KafkaTopicConfig.ORDER_CANCEL_TOPIC, cancel))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        assertThrows(ExecutionException.class, () -> producer.sendCancelMessage(cancel));
    }

    @Test
    void sendAsyncCancelMessage_keyedByOrderNumber() {
        when(cancelTemplate.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());

        producer.sendAsyncCancelMessage(cancel);

        verify(cancelTemplate).send(KafkaTopicConfig.ORDER_CANCEL_TOPIC, "OKS-SGN-1-abc", cancel);
    }

    @Test
    void emailProducer_sendsToEmailTopicAndWaitsForBroker() throws Exception {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, EmailMQMessage> emailTemplate = mock(KafkaTemplate.class);
        EmailMQMessage email = new EmailMQMessage("tok", "mid", "VERIFY_EMAIL", "a@x.com", "123456", Map.of(), 1L);
        when(emailTemplate.send(KafkaTopicConfig.EMAIL_TOPIC, email))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        // Outbox chỉ đánh dấu đã gửi khi broker xác nhận; lỗi phải ném ra để event được gửi lại
        assertThrows(ExecutionException.class, () -> new KafkaEmailProducer(emailTemplate).sendAndAwaitAck(email));
    }
}
