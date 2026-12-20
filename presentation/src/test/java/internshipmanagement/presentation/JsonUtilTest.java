package internshipmanagement.presentation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonUtilTest {

    @Test
    void roundTripsObjectAndPrimitives() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("name", "Alice \"Dev\"");
        input.put("count", 42);
        input.put("active", true);
        input.put("date", LocalDate.of(2026, 12, 20));
        input.put("note", null);
        input.put("tags", List.of("java", "react"));

        String json = JsonUtil.toJson(input);
        Map<String, Object> parsed = JsonUtil.parseObject(json);

        assertEquals("Alice \"Dev\"", JsonUtil.asString(parsed, "name"));
        assertEquals(42L, JsonUtil.asLong(parsed, "count"));
        assertEquals(Boolean.TRUE, parsed.get("active"));
        assertEquals(LocalDate.of(2026, 12, 20), JsonUtil.asLocalDate(parsed, "date"));
        assertNull(parsed.get("note"));
        assertTrue(parsed.get("tags") instanceof List<?>);
    }
}

