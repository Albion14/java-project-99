package hexlet.code.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TestFixtures {
  public static final String ADMIN_EMAIL = "hexlet@example.com";
  public static final String ADMIN_PASSWORD = "qwerty";
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private TestFixtures() {}

  public static String login() {
    return login(ADMIN_EMAIL, ADMIN_PASSWORD);
  }

  public static String login(String email, String password) {
    return json(Map.of("username", email, "password", password));
  }

  public static String label(String name) {
    return json(Map.of("name", name));
  }

  public static String task(String title, String status, Long assignee, List<Long> labels) {
    Map<String, Object> fields = new LinkedHashMap<>();
    fields.put("title", title);
    fields.put("status", status);
    fields.put("assignee_id", assignee);
    fields.put("taskLabelIds", labels);
    return json(fields);
  }

  public static String user(String email, String password) {
    return json(Map.of("email", email, "password", password));
  }

  public static String status(String name, String slug) {
    return json(Map.of("name", name, "slug", slug));
  }

  public static String json(Map<String, ?> fields) {
    try {
      return MAPPER.writeValueAsString(fields);
    } catch (JsonProcessingException exception) {
      throw new IllegalArgumentException("Invalid test fixture", exception);
    }
  }
}
