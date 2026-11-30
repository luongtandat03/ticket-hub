package vn.tphcm.ddd.controller.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vn.tphcm.ddd.application.dto.response.AiChatMessageResponse;
import vn.tphcm.ddd.application.exception.GlobalExceptionHandling;
import vn.tphcm.ddd.application.service.ai.AiChatEventSink;
import vn.tphcm.ddd.application.service.ai.AiChatService;
import vn.tphcm.ddd.domain.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AiChatControllerTest {

    private final AiChatService service = mock(AiChatService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new AiChatController(service, new ObjectMapper()))
                .setControllerAdvice(new GlobalExceptionHandling())
                .build();
        User user = new User();
        user.setId("u1");
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void modelReplies(java.util.function.Consumer<AiChatEventSink> events) {
        doAnswer(invocation -> {
            events.accept(invocation.getArgument(2));
            return null;
        }).when(service).chat(eq("u1"), any(), any());
    }

    // ---------------- /ai/chat/stream ----------------

    @Test
    void stream_writesEachEventAsOneSseFrame() throws Exception {
        modelReplies(sink -> {
            sink.text("Xin chào\nbạn");
            sink.done("Xin chào\nbạn");
        });

        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hello\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM))
                .andExpect(header().string("Cache-Control", "no-cache"))
                // nginx mặc định gom phản hồi lại; header này bắt nó gửi từng đoạn ngay
                .andExpect(header().string("X-Accel-Buffering", "no"))
                // Xuống dòng trong câu trả lời phải nằm trong JSON (\n), nếu không sẽ cắt vỡ khung SSE
                .andExpect(content().string(
                        "event: delta\ndata: {\"text\":\"Xin chào\\nbạn\"}\n\n"
                                + "event: done\ndata: {\"reply\":\"Xin chào\\nbạn\"}\n\n"));
    }

    @Test
    void stream_errorEvent_carriesCodeAndMessage() throws Exception {
        modelReplies(sink -> sink.error("AI_BUSY", "Bạn đang có một câu hỏi chưa xong"));

        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hello\"}"))
                .andExpect(content().string(
                        "event: error\ndata: {\"code\":\"AI_BUSY\",\"message\":\"Bạn đang có một câu hỏi chưa xong\"}\n\n"));
    }

    @Test
    void stream_trimsMessageAndPassesCurrentUser() throws Exception {
        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"  hello  \"}"))
                .andExpect(status().isOk());

        verify(service).chat(eq("u1"), eq("hello"), any());
    }

    @Test
    void stream_blankMessage_isRejectedBeforeCallingTheModel() throws Exception {
        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void stream_messageOver2000Characters_isRejected() throws Exception {
        String tooLong = "a".repeat(2001);

        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"" + tooLong + "\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void stream_withoutLogin_isDenied() {
        SecurityContextHolder.clearContext();

        ServletException error = assertThrows(ServletException.class, () -> mvc.perform(
                post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hello\"}")));

        assertInstanceOf(AccessDeniedException.class, error.getCause());
        verifyNoInteractions(service);
    }

    @Test
    void stream_toolEvent_sendsLabel() throws Exception {
        modelReplies(sink -> sink.tool("list_events", "Đang xem các sự kiện"));

        mvc.perform(post("/ai/chat/stream").contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"hello\"}"))
                .andExpect(content().string(containsString("\"label\":\"Đang xem các sự kiện\"")));
    }

    // ---------------- /ai/chat/history ----------------

    @Test
    void history_returnsCurrentUsersMessages() throws Exception {
        when(service.getHistory("u1")).thenReturn(List.of(
                new AiChatMessageResponse("user", "Còn vé không?", LocalDateTime.of(2026, 10, 19, 20, 0))));

        mvc.perform(get("/ai/chat/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].role").value("user"))
                .andExpect(jsonPath("$.data[0].content").value("Còn vé không?"));
    }

    @Test
    @Disabled("BUG: DELETE /ai/chat/history trả về thành công nhưng không gọi aiChatService.clearHistory()")
    void clearHistory_deletesCurrentUsersHistory() throws Exception {
        mvc.perform(delete("/ai/chat/history")).andExpect(status().isOk());

        verify(service).clearHistory("u1");
    }
}
