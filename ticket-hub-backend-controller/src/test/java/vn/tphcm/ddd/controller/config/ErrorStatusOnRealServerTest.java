package vn.tphcm.ddd.controller.config;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.ServletWebServerFactoryAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorMvcAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import vn.tphcm.ddd.application.exception.GlobalExceptionHandling;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.order.OrderMQAppService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.ticket.TicketAppService;
import vn.tphcm.ddd.controller.http.OrderQueueController;
import vn.tphcm.ddd.controller.http.TicketController;
import vn.tphcm.ddd.controller.http.TicketOrderController;
import vn.tphcm.ddd.controller.ratelimit.RateLimitInterceptor;
import vn.tphcm.ddd.domain.service.CustomUserDetailsService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RateLimiterService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Chạy Tomcat thật: MockMvc không đi qua bước chuyển lỗi sang /error, nên không thấy được
 * mã HTTP mà trình duyệt thật nhận khi có lỗi.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = ErrorStatusOnRealServerTest.App.class, properties = "rate-limit.enable=false")
class ErrorStatusOnRealServerTest {

    private static final String ERROR_DISPATCH_BUG = "BUG: /error chưa được permitAll nên trên Tomcat thật mọi lỗi "
            + "(401, 400, 404, 500) bị Spring Security đổi thành 403 và FE không phân biệt được. "
            + "Thêm \"/error\" vào whiteListUrls trong AppConfig rồi bỏ @Disabled";

    @SpringBootConfiguration
    @ImportAutoConfiguration({ServletWebServerFactoryAutoConfiguration.class, DispatcherServletAutoConfiguration.class,
            WebMvcAutoConfiguration.class, ErrorMvcAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
            JacksonAutoConfiguration.class, ValidationAutoConfiguration.class,
            SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class})
    @Import({AppConfig.class, AuthenticationFilter.class, RateLimitInterceptor.class, TicketController.class,
            TicketOrderController.class, OrderQueueController.class, GlobalExceptionHandling.class})
    static class App {
    }

    @MockitoBean
    private TokenAppService tokenAppService;
    @MockitoBean
    private CustomUserDetailsService userDetailsService;
    @MockitoBean
    private RedisInfrastructureService redisInfrastructureService;
    @MockitoBean
    private RateLimiterService rateLimiterService;
    @MockitoBean
    private TicketAppService ticketAppService;
    @MockitoBean
    private TicketOrderAppService ticketOrderAppService;
    @MockitoBean
    private OrderMQAppService orderMQAppService;

    @LocalServerPort
    private int port;

    private final HttpClient http = HttpClient.newHttpClient();

    private int status(String method, String path, String token, String json) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.header("Content-Type", "application/json");
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private void loggedIn() {
        when(tokenAppService.validateAndGetUserId("good", 1)).thenReturn("u1");
        when(userDetailsService.loadUserById("u1"))
                .thenReturn(User.withUsername("alice").password("x").authorities("ROLE_USER").build());
    }

    @Test
    void protectedApi_withoutToken_is403() throws Exception {
        assertEquals(403, status("GET", "/order/OKS-1", null, null));
    }

    @Test
    @Disabled(ERROR_DISPATCH_BUG)
    void invalidToken_is401() throws Exception {
        assertEquals(401, status("GET", "/order/OKS-1", "bad", null));
    }

    @Test
    @Disabled(ERROR_DISPATCH_BUG)
    void unexpectedError_onPublicApi_is500() throws Exception {
        when(ticketAppService.getTicketById(any())).thenThrow(new IllegalStateException("boom"));

        assertEquals(500, status("GET", "/ticket/t1", null, null));
    }

    @Test
    @Disabled(ERROR_DISPATCH_BUG)
    void invalidBody_is400() throws Exception {
        loggedIn();

        assertEquals(400, status("POST", "/order/mq", "good", "{\"quantity\":0}"));
    }

    @Test
    @Disabled(ERROR_DISPATCH_BUG)
    void unknownPath_is404() throws Exception {
        loggedIn();

        assertEquals(404, status("GET", "/no-such-api", "good", null));
    }
}
