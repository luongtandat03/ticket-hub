package vn.tphcm.ddd.controller.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.domain.service.CustomUserDetailsService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthenticationFilterTest {

    private final TokenAppService tokens = mock(TokenAppService.class);
    private final CustomUserDetailsService users = mock(CustomUserDetailsService.class);
    private final AuthenticationFilter filter =
            new AuthenticationFilter(tokens, users, mock(RedisInfrastructureService.class));

    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/order/OKS-1");
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final FilterChain chain = mock(FilterChain.class);

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void noAuthorizationHeader_passesThroughAnonymously() throws Exception {
        // API công khai vẫn chạy; API cần đăng nhập sẽ bị Spring Security chặn ở bước sau
        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(tokens, users);
    }

    @Test
    void nonBearerHeader_isIgnored() throws Exception {
        request.addHeader("Authorization", "Basic YWxpY2U6cHc=");

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(tokens);
    }

    @Test
    void invalidOrRevokedToken_returns401AndStopsTheChain() throws Exception {
        request.addHeader("Authorization", "Bearer bad");
        when(tokens.validateAndGetUserId("bad", 1)).thenReturn(null);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void validToken_authenticatesUserWithTheirAuthorities() throws Exception {
        request.addHeader("Authorization", "Bearer good");
        when(tokens.validateAndGetUserId("good", 1)).thenReturn("u1");
        UserDetails alice = User.withUsername("alice").password("x").authorities("ROLE_USER", "ORDER_READ").build();
        when(users.loadUserById("u1")).thenReturn(alice);

        filter.doFilter(request, response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertSame(alice, auth.getPrincipal());
        assertEquals(List.of("ORDER_READ", "ROLE_USER"),
                auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList());
        verify(chain).doFilter(request, response);
    }

    @Test
    void tokenOfDeletedUser_returns401() throws Exception {
        request.addHeader("Authorization", "Bearer good");
        when(tokens.validateAndGetUserId("good", 1)).thenReturn("u1");
        when(users.loadUserById("u1")).thenReturn(null);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void alreadyAuthenticated_doesNotReloadTheUser() throws Exception {
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken("alice", null, List.of()));
        request.addHeader("Authorization", "Bearer good");
        when(tokens.validateAndGetUserId("good", 1)).thenReturn("u1");

        filter.doFilter(request, response, chain);

        verify(users, never()).loadUserById(any());
        verify(chain).doFilter(request, response);
    }
}
