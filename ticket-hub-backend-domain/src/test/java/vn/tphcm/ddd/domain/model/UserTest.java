package vn.tphcm.ddd.domain.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void authorities_areRolesWithPrefixPlusTheirPermissionsWithoutDuplicates() {
        Role admin = new Role("Admin", "ADMIN",
                List.of(new Permission("Xem đơn", "ORDER_READ"), new Permission("Huỷ đơn", "ORDER_CANCEL")));
        Role customer = new Role("Customer", "USER", List.of(new Permission("Xem đơn", "ORDER_READ")));
        User user = User.builder().roles(List.of(admin, customer)).build();

        Set<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        // hasRole("ADMIN") của Spring Security tìm "ROLE_ADMIN"; quyền dùng chung giữa các role chỉ xuất hiện một lần
        assertEquals(Set.of("ROLE_ADMIN", "ROLE_USER", "ORDER_READ", "ORDER_CANCEL"), authorities);
        assertEquals(4, user.getAuthorities().size());
    }

    @Test
    void userWithoutRoles_hasNoAuthorities() {
        assertTrue(User.builder().roles(List.of()).build().getAuthorities().isEmpty());
    }

    @Test
    void onlyVerifiedAccounts_areEnabled() {
        // Đăng ký xong status = 0, xác thực OTP xong mới thành 1
        assertFalse(User.builder().status(0).build().isEnabled());
        assertTrue(User.builder().status(1).build().isEnabled());
        assertFalse(User.builder().status(2).build().isEnabled());
    }
}
