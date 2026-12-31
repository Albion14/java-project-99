package hexlet.code.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.model.User;
import hexlet.code.repository.UserRepository;
import hexlet.code.support.ControllerTestSupport;
import hexlet.code.support.TestFixtures;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class UserControllerTest extends ControllerTestSupport {
  private static final String ADMIN_EMAIL = "hexlet@example.com";

  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;
  @Autowired private PasswordEncoder passwordEncoder;
  @Autowired private ObjectMapper objectMapper;
  private String adminToken;

  @BeforeEach
  void cleanUsersExceptAdmin() {
    userRepository.findAll().stream()
        .filter(user -> !ADMIN_EMAIL.equals(user.getEmail()))
        .forEach(userRepository::delete);
    adminToken = login(ADMIN_EMAIL, "qwerty");
  }

  @Test
  void createsUserAndDoesNotReturnPassword() throws Exception {
    String request =
        objectMapper.writeValueAsString(
            Map.of(
                "email", "john@example.com",
                "firstName", "John",
                "lastName", "Doe",
                "password", "secret"));

    mockMvc
        .perform(
            post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.email").value("john@example.com"))
        .andExpect(jsonPath("$.firstName").value("John"))
        .andExpect(jsonPath("$.password").doesNotExist());

    User user = userRepository.findByEmail("john@example.com").orElseThrow();
    org.junit.jupiter.api.Assertions.assertNotEquals("secret", user.getPassword());
    org.junit.jupiter.api.Assertions.assertTrue(
        passwordEncoder.matches("secret", user.getPassword()));
  }

  @Test
  void getsUserAndListsUsers() throws Exception {
    User user = userRepository.save(new User("John", "Doe", "john@example.com", "encoded"));

    mockMvc
        .perform(get("/api/users/" + user.getId()).header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("john@example.com"))
        .andExpect(jsonPath("$.password").doesNotExist());

    mockMvc
        .perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].email", hasItem("john@example.com")))
        .andExpect(jsonPath("$[*].password").doesNotExist());
  }

  @Test
  void paginatesAndSortsUsersForReactAdmin() throws Exception {
    User first = userRepository.save(new User("Aaron", "A", "aaron@example.com", "encoded"));
    userRepository.save(new User("Zed", "Z", "zed@example.com", "encoded"));

    mockMvc
        .perform(
            get("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .param("_start", "0")
                .param("_end", "1")
                .param("_sort", "email")
                .param("_order", "ASC"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "3"))
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].email").value("aaron@example.com"));

    mockMvc
        .perform(
            get("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .param("id", first.getId().toString()))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "1"))
        .andExpect(jsonPath("$[0].id").value(first.getId()));
  }

  @Test
  void partiallyUpdatesUser() throws Exception {
    User user =
        userRepository.save(
            new User("John", "Doe", "john@example.com", passwordEncoder.encode("secret")));
    String ownerToken = login("john@example.com", "secret");
    String request = objectMapper.writeValueAsString(Map.of("email", "johnny@example.com"));

    mockMvc
        .perform(
            put("/api/users/" + user.getId())
                .header("Authorization", "Bearer " + ownerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("johnny@example.com"))
        .andExpect(jsonPath("$.firstName").value("John"))
        .andExpect(jsonPath("$.lastName").value("Doe"));
  }

  @Test
  void rejectsDuplicateEmails() throws Exception {
    mockMvc
        .perform(
            post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestFixtures.user(ADMIN_EMAIL, "secret")))
        .andExpect(status().isBadRequest());

    User user =
        userRepository.save(
            new User("John", "Doe", "john@example.com", passwordEncoder.encode("secret")));
    String ownerToken = login("john@example.com", "secret");
    mockMvc
        .perform(
            put("/api/users/" + user.getId())
                .header("Authorization", "Bearer " + ownerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"hexlet@example.com\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void rejectsInvalidUserData() throws Exception {
    String request =
        objectMapper.writeValueAsString(Map.of("email", "not-an-email", "password", "xy"));

    mockMvc
        .perform(
            post("/api/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
        .andExpect(status().isBadRequest());
  }

  @Test
  void deletesUser() throws Exception {
    User user =
        userRepository.save(
            new User("John", "Doe", "john@example.com", passwordEncoder.encode("secret")));
    String ownerToken = login("john@example.com", "secret");

    mockMvc
        .perform(
            delete("/api/users/" + user.getId()).header("Authorization", "Bearer " + ownerToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(user.getId()));
    mockMvc
        .perform(get("/api/users/" + user.getId()).header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isNotFound());
  }

  @Test
  void createsDefaultAdminWithHashedPassword() {
    User admin = userRepository.findByEmail(ADMIN_EMAIL).orElseThrow();

    org.junit.jupiter.api.Assertions.assertTrue(
        passwordEncoder.matches("qwerty", admin.getPassword()));
  }

  @Test
  void returnsUnauthorizedForInvalidCredentialsAndAnonymousRequests() throws Exception {
    String request =
        objectMapper.writeValueAsString(Map.of("username", ADMIN_EMAIL, "password", "wrong"));

    mockMvc
        .perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(request))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
  }

  @Test
  void forbidsUpdatingAnotherUser() throws Exception {
    User user =
        userRepository.save(
            new User("John", "Doe", "john@example.com", passwordEncoder.encode("secret")));
    String request = objectMapper.writeValueAsString(Map.of("firstName", "Jane"));

    mockMvc
        .perform(
            put("/api/users/" + user.getId())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
        .andExpect(status().isForbidden());
  }

  @Test
  void allowsPublicWelcomeRoute() throws Exception {
    mockMvc.perform(get("/welcome")).andExpect(status().isOk());
  }

  @Test
  void servesFrontendWithoutAuthentication() throws Exception {
    mockMvc.perform(get("/")).andExpect(status().isOk());

    String html =
        mockMvc
            .perform(get("/index.html"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    Matcher asset = Pattern.compile("/assets/[^\" ]+\\.js").matcher(html);
    org.junit.jupiter.api.Assertions.assertTrue(asset.find());
    mockMvc.perform(get(asset.group())).andExpect(status().isOk());
  }

  private String login(String username, String password) {
    try {
      String request = TestFixtures.login(username, password);
      return mockMvc
          .perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(request))
          .andExpect(status().isOk())
          .andReturn()
          .getResponse()
          .getContentAsString();
    } catch (Exception exception) {
      throw new IllegalStateException("Test login failed", exception);
    }
  }
}
