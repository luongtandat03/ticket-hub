package vn.tphcm.ddd.controller.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import vn.tphcm.ddd.application.dto.response.TicketOrderResponse;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.application.exception.GlobalExceptionHandling;
import vn.tphcm.ddd.application.service.authentication.AuthenticationAppService;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.excel.ExportExcelService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.ticket.TicketAppService;
import vn.tphcm.ddd.controller.http.AuthenticationController;
import vn.tphcm.ddd.controller.http.ExcelController;
import vn.tphcm.ddd.controller.http.TicketController;
import vn.tphcm.ddd.controller.http.TicketOrderController;
import vn.tphcm.ddd.controller.ratelimit.RateLimitInterceptor;
import vn.tphcm.ddd.domain.service.CustomUserDetailsService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RateLimiterService;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Dựng đúng cấu hình bảo mật thật (AppConfig + AuthenticationFilter + RateLimitInterceptor), không cần Redis/DB.
 * ControllersTest dùng MockMvc standalone nên không đi qua lớp này.
 */
@WebMvcTest
@ContextConfiguration(classes = {AppConfig.class, SecurityConfigTest.MethodSecurityConfig.class,
        AuthenticationFilter.class, RateLimitInterceptor.class, AuthenticationController.class, TicketController.class,
        TicketOrderController.class, ExcelController.class, GlobalExceptionHandling.class})
@TestPropertySource(properties = {"rate-limit.enable=true", "frontend.url=" + SecurityConfigTest.FRONTEND})
class SecurityConfigTest {

    /** App thật bật @EnableMethodSecurity ở StartApplication; test không nạp class đó nên bật lại ở đây. */
    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    // AppConfig reads the CORS origin from frontend.url (FRONTEND_URL in .env)
    static final String FRONTEND = "http://localhost:5173";
    private static final String REGISTER_BODY =
            "{\"username\":\"a\",\"email\":\"a@x.com\",\"password\":\"pw\",\"phoneNumber\":\"090\"}";

    @Autowired
    private MockMvc mvc;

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
    private ExportExcelService exportExcelService;
    @MockitoBean
    private AuthenticationAppService authenticationAppService;

    @BeforeEach
    void setUp() {
        when(rateLimiterService.tryAcquire(anyString(), anyInt(), any(Duration.class)))
                .thenReturn(new RateLimiterService.Result(true, 49, 0));
        when(ticketAppService.getTicketById(any())).thenReturn(new TicketResponse());
        when(ticketOrderAppService.findByOrderNumber(any())).thenReturn(new TicketOrderResponse());
    }

    private void tokenBelongsTo(String token, String userId) {
        tokenBelongsTo(token, userId, "alice", "ROLE_USER");
    }

    private void tokenBelongsTo(String token, String userId, String username, String role) {
        when(tokenAppService.validateAndGetUserId(token, 1)).thenReturn(userId);
        when(userDetailsService.loadUserById(userId))
                .thenReturn(User.withUsername(username).password("x").authorities(role).build());
    }

    // ---------------- whitelist và đăng nhập ----------------

    @Test
    void publicTicketApi_worksWithoutToken() throws Exception {
        mvc.perform(get("/ticket/t1")).andExpect(status().isOk());
    }

    @Test
    void protectedApi_withoutToken_isForbidden() throws Exception {
        mvc.perform(get("/order/OKS-1")).andExpect(status().isForbidden());

        verifyNoInteractions(ticketOrderAppService);
    }

    @Test
    void protectedApi_withInvalidToken_is401() throws Exception {
        when(tokenAppService.validateAndGetUserId("bad", 1)).thenReturn(null);

        mvc.perform(get("/order/OKS-1").header("Authorization", "Bearer bad"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(ticketOrderAppService);
    }

    @Test
    void protectedApi_withValidToken_reachesController() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(get("/order/OKS-1").header("Authorization", "Bearer good"))
                .andExpect(status().isOk());

        verify(ticketOrderAppService).findByOrderNumber("OKS-1");
    }

    @Test
    void onlyHealthAndPrometheusActuatorEndpoints_arePublic() throws Exception {
        // 404 nghĩa là Security đã cho qua (test này không nạp actuator); 403 nghĩa là bị chặn
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isNotFound());
        mvc.perform(get("/actuator/health")).andExpect(status().isNotFound());
        mvc.perform(get("/actuator/env")).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/heapdump")).andExpect(status().isForbidden());
    }

    // ---------------- API chỉ dành cho admin (@PreAuthorize) ----------------

    @Test
    void exportExcel_withoutLogin_isForbidden() throws Exception {
        mvc.perform(post("/export").param("nTable", "202610")).andExpect(status().isForbidden());

        verifyNoInteractions(exportExcelService);
    }

    @Test
    void exportExcel_normalUser_isForbidden() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(post("/export").param("nTable", "202610").header("Authorization", "Bearer good"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(exportExcelService);
    }

    @Test
    void exportExcel_admin_isAllowed() throws Exception {
        tokenBelongsTo("admin-token", "a1", "admin", "ROLE_ADMIN");

        mvc.perform(post("/export").param("nTable", "202610").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());

        verify(exportExcelService).exportData(any(), eq("202610"));
    }

    /** The old PUT /order/{ticketId}/{quantity}/cas changed stock without an order; it is gone and must stay gone. */
    @Test
    void changingStockDirectly_normalUser_isRejected() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(put("/order/t1/-5/cas").header("Authorization", "Bearer good"))
                .andExpect(status().is4xxClientError());

        verifyNoInteractions(ticketOrderAppService);
    }

    /** Form fields as the admin page or Bruno sends them: datetime-local values, no seconds. */
    private MockHttpServletRequestBuilder createTicketForm(String artist) {
        return multipart("/ticket")
                .file(new MockMultipartFile("file", "adele.jpg", "image/jpeg", new byte[]{1, 2, 3}))
                .param("name", "Adele Live")
                .param("description", "Best of")
                .param("artist", artist)
                .param("city", "London")
                .param("startTime", "2027-10-17T19:00")
                .param("endTime", "2027-10-19T23:00");
    }

    @Test
    void createTicket_withoutLogin_isForbidden() throws Exception {
        mvc.perform(createTicketForm("Adele")).andExpect(status().isForbidden());

        verify(ticketAppService, never()).createTicket(any(), any(), any(), any(), any(), any(), any(), anyLong(), any());
    }

    @Test
    void createTicket_normalUser_isForbidden() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(createTicketForm("Adele").header("Authorization", "Bearer good"))
                .andExpect(status().isForbidden());

        verify(ticketAppService, never()).createTicket(any(), any(), any(), any(), any(), any(), any(), anyLong(), any());
    }

    @Test
    void createTicket_admin_passesFormFieldsAndFileToService() throws Exception {
        tokenBelongsTo("admin-token", "a1", "admin", "ROLE_ADMIN");

        mvc.perform(createTicketForm("Adele").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());

        verify(ticketAppService).createTicket(eq("Adele Live"), eq("Best of"), eq("Adele"), eq("London"),
                eq(LocalDateTime.of(2027, 10, 17, 19, 0)), eq(LocalDateTime.of(2027, 10, 19, 23, 0)),
                any(), eq(3L), eq("image/jpeg"));
    }

    @Test
    void createTicket_missingArtist_isBadRequest() throws Exception {
        tokenBelongsTo("admin-token", "a1", "admin", "ROLE_ADMIN");

        mvc.perform(createTicketForm("").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isBadRequest());

        verify(ticketAppService, never()).createTicket(any(), any(), any(), any(), any(), any(), any(), anyLong(), any());
    }

    @Test
    void listingAllOrdersOfAMonth_normalUser_isForbidden() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(get("/order/list").param("nTable", "202610").header("Authorization", "Bearer good"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ticketOrderAppService);
    }

    // ---------------- CORS ----------------

    @Test
    void corsPreflight_fromFrontend_isAllowedWithCredentials() throws Exception {
        mvc.perform(options("/order/OKS-1")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "DELETE")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void corsPreflight_fromOtherSite_isRejected() throws Exception {
        mvc.perform(options("/order/OKS-1")
                        .header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "DELETE"))
                .andExpect(status().isForbidden());
    }

    // ---------------- phạm vi của rate limit ----------------

    @Test
    void rateLimit_appliesToProtectedApis() throws Exception {
        tokenBelongsTo("good", "u1");

        mvc.perform(get("/order/OKS-1").header("Authorization", "Bearer good"));

        verify(rateLimiterService).tryAcquire(anyString(), anyInt(), any(Duration.class));
    }

    @Test
    void rateLimit_skipsPublicTicketApis() throws Exception {
        mvc.perform(get("/ticket/t1")).andExpect(status().isOk());

        verifyNoInteractions(rateLimiterService);
    }

    @Test
    void register_isRateLimitedPerClient() throws Exception {
        // Đăng ký không có giới hạn nào khác trong service, nên interceptor phải chạy cho endpoint này
        mvc.perform(post("/identity/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTER_BODY))
                .andExpect(status().isOk());

        verify(rateLimiterService).tryAcquire(anyString(), eq(10), eq(Duration.ofSeconds(60)));
    }
}
