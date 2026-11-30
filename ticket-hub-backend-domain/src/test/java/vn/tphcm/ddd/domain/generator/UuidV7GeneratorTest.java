package vn.tphcm.ddd.domain.generator;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UuidV7GeneratorTest {

    private final UuidV7Generator generator = new UuidV7Generator();

    private List<String> generate(int count) {
        return IntStream.range(0, count).mapToObj(i -> (String) generator.generate(null, null)).toList();
    }

    @Test
    void idsAreUniqueAndTimeOrdered_soNewRowsAppendToTheEndOfTheIndex() {
        // ID ngẫu nhiên (v4) chèn vào giữa B-tree của khóa chính, làm phân mảnh index khi ghi nhiều
        List<String> ids = generate(1000);

        assertEquals(1000, new HashSet<>(ids).size());
        assertEquals(ids.stream().sorted().toList(), ids);
    }

    @Test
    void generatesVersion7Uuid() {
        UUID id = UUID.fromString((String) generator.generate(null, null));

        assertEquals(7, id.version());
    }
}
