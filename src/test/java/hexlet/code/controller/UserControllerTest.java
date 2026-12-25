package hexlet.code.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.model.User;
import hexlet.code.repository.UserRepository;
import java.util.Map;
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
class UserControllerTest {
    private static final String ADMIN_EMAIL = "hexlet@example.com";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    @BeforeEach
    void cleanUsersExceptAdmin() {
        userRepository.findAll().stream()
                .filter(user -> !ADMIN_EMAIL.equals(user.getEmail()))
                .forEach(userRepository::delete);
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

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.password").doesNotExist());

        User user = userRepository.findByEmail("john@example.com").orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals("secret", user.getPassword());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("secret", user.getPassword()));
    }

    @Test
    void getsUserAndListsUsers() throws Exception {
        User user = userRepository.save(new User("John", "Doe", "john@example.com", "encoded"));

        mockMvc.perform(get("/api/users/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email", hasItem("john@example.com")))
                .andExpect(jsonPath("$[*].password").doesNotExist());
    }

    @Test
    void partiallyUpdatesUser() throws Exception {
        User user = userRepository.save(new User("John", "Doe", "john@example.com", "encoded"));
        String request = objectMapper.writeValueAsString(Map.of("email", "johnny@example.com"));

        mockMvc.perform(
                        put("/api/users/" + user.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("johnny@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    void rejectsInvalidUserData() throws Exception {
        String request =
                objectMapper.writeValueAsString(
                        Map.of("email", "not-an-email", "password", "xy"));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletesUser() throws Exception {
        User user = userRepository.save(new User("John", "Doe", "john@example.com", "encoded"));

        mockMvc.perform(delete("/api/users/" + user.getId())).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/users/" + user.getId())).andExpect(status().isNotFound());
    }

    @Test
    void createsDefaultAdminWithHashedPassword() {
        User admin = userRepository.findByEmail(ADMIN_EMAIL).orElseThrow();

        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches("qwerty", admin.getPassword()));
    }
}
