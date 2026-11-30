package vn.tphcm.ddd.infrastructure.cache;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import vn.tphcm.ddd.infrastructure.cache.redis.impl.RedisInfrastructureServiceImpl;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RedisInfrastructureServiceImplTest {

    record Seat(String name, int quantity) {
    }

    @SuppressWarnings("unchecked")
    private final RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, Object> values = mock(ValueOperations.class);
    private final RedisInfrastructureServiceImpl redis =
            new RedisInfrastructureServiceImpl(redisTemplate, mock(StringRedisTemplate.class), new ObjectMapper());

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(values);
    }

    // ---------------- không ghi bí mật ra log ----------------

    @Test
    void tokensAndOtpsNeverReachTheLogs() {
        Logger logger = (Logger) LoggerFactory.getLogger("REDIS-INFRASTRUCTURE-SERVICE");
        Level previousLevel = logger.getLevel();
        ListAppender<ILoggingEvent> logs = new ListAppender<>();
        logs.start();
        logger.addAppender(logs);
        logger.setLevel(Level.DEBUG);
        when(values.get("otp-key")).thenReturn("483920");
        try {
            redis.setToken("token-key", "eyJ.secret.jwt", Duration.ofMinutes(5));
            redis.setOTP("otp-key", "483920");
            redis.getString("otp-key");
        } finally {
            logger.detachAppender(logs);
            logger.setLevel(previousLevel);
        }

        List<String> leaked = logs.list.stream().map(ILoggingEvent::getFormattedMessage)
                .filter(message -> message.contains("eyJ.secret.jwt") || message.contains("483920")).toList();
        assertEquals(List.of(), leaked);
    }

    // ---------------- cache object ----------------

    @Test
    void setObject_cachesFor15Minutes() {
        redis.setObject("k", "v");

        verify(values).set("k", "v", Duration.ofMinutes(15));
    }

    @Test
    void setObject_blankKey_isIgnored() {
        redis.setObject("", "v");
        redis.setObject(null, "v");

        verifyNoInteractions(values);
    }

    @Test
    void setObject_redisDown_doesNotBreakTheCaller() {
        // Cache chỉ là lớp phụ: Redis lỗi thì request vẫn phải chạy tiếp bằng dữ liệu DB
        doThrow(new RuntimeException("redis down")).when(values).set(anyString(), any(), any(Duration.class));

        assertDoesNotThrow(() -> redis.setObject("k", "v"));
    }

    @Test
    void getObject_missingKey_returnsNull() {
        assertNull(redis.getObject("k", Seat.class));
    }

    @Test
    void getObject_convertsStoredValueToTargetType() {
        // RedisTemplate trả về Map khi đọc JSON; phải đổi lại thành đúng kiểu
        when(values.get("k")).thenReturn(Map.of("name", "VIP", "quantity", 2));

        assertEquals(new Seat("VIP", 2), redis.getObject("k", Seat.class));
    }

    @Test
    void getObject_corruptedValue_isDeletedSoNextReadReloadsFromDb() {
        when(values.get("k")).thenReturn("not-a-seat");

        assertNull(redis.getObject("k", Seat.class));
        verify(redisTemplate).delete("k");
    }

    // ---------------- OTP và blacklist ----------------

    @Test
    void setOTP_expiresAfter10Minutes() {
        redis.setOTP("VERIFY:a@x.com:123:EMAIL", "123456");

        verify(values).set("VERIFY:a@x.com:123:EMAIL", "123456", Duration.ofMinutes(10));
    }

    @Test
    void addBlacklistToken_expiresWithTheGivenRemainingLifetime() {
        redis.addBlacklistToken("BL:tok", "tok", Duration.ofSeconds(90));

        verify(values).set("BL:tok", "tok", Duration.ofSeconds(90));
    }

    @Test
    void isBlacklisted_checksWhetherKeyExists() {
        when(redisTemplate.hasKey("BL:tok")).thenReturn(true);

        assertTrue(redis.isBlacklisted("BL:tok"));
        assertFalse(redis.isBlacklisted("BL:other"));
    }

    @Test
    void isBlacklisted_nullKey_isFalseWithoutCallingRedis() {
        assertFalse(redis.isBlacklisted(null));

        verify(redisTemplate, never()).hasKey(any());
    }
}
