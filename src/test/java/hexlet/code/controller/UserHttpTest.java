package hexlet.code.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:h2:mem:http-test")
@ActiveProfiles("dev")
class UserHttpTest {
  @Autowired private TestRestTemplate http;

  @Test
  void preservesErrorStatusesOverHttp() {
    assertEquals(
        HttpStatus.UNAUTHORIZED, http.getForEntity("/api/users", String.class).getStatusCode());

    String token =
        http.postForEntity(
                "/api/login",
                Map.of("username", "hexlet@example.com", "password", "qwerty"),
                String.class)
            .getBody();
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    HttpEntity<Void> request = new HttpEntity<>(headers);

    assertEquals(
        HttpStatus.NOT_FOUND,
        http.exchange("/api/users/999999", HttpMethod.GET, request, String.class).getStatusCode());
  }
}
