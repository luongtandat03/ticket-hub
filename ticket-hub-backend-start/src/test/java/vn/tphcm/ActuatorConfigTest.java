package vn.tphcm;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Security chỉ cho khách gọi /actuator/health và /actuator/prometheus; mọi endpoint actuator khác
 * chỉ cần đăng nhập (ai cũng tự đăng ký được) là gọi được, nên phải tắt chúng ngay trong cấu hình.
 */
class ActuatorConfigTest {

    @SuppressWarnings("unchecked")
    private Object exposureInclude() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/application.yml")) {
            assertNotNull(in, "không tìm thấy application.yml");
            Map<String, Object> node = new Yaml().load(in);
            for (String key : List.of("management", "endpoints", "web", "exposure")) {
                node = (Map<String, Object>) node.get(key);
                assertNotNull(node, "thiếu management.endpoints.web.exposure");
            }
            return node.get("include");
        }
    }

    /** '*' would let any logged-in user download /actuator/heapdump (DB password, JWT and VNPay secrets). */
    @Test
    void onlyHealthAndPrometheusAreExposed() throws Exception {
        Object include = exposureInclude();
        // Spring splits a plain string on commas but takes every list item as ONE endpoint id:
        // "- health,prometheus" is a single id containing a comma and the app fails to start
        List<String> ids = include instanceof List<?> items
                ? items.stream().map(item -> String.valueOf(item).trim()).toList()
                : Arrays.stream(String.valueOf(include).split(",")).map(String::trim).toList();

        ids.forEach(id -> assertTrue(id.matches("[A-Za-z0-9.-]+"), "endpoint id không hợp lệ: '" + id + "'"));
        assertEquals(Set.of("health", "prometheus"), Set.copyOf(ids));
    }
}
