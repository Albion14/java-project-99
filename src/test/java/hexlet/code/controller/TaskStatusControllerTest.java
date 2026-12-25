package hexlet.code.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.component.DataInitializer;
import hexlet.code.model.TaskStatus;
import hexlet.code.repository.TaskStatusRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class TaskStatusControllerTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private TaskStatusRepository repository;
  @Autowired private DataInitializer initializer;
  private String token;

  @BeforeEach
  void login() throws Exception {
    token =
        mockMvc
            .perform(
                post("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"username":"hexlet@example.com","password":"qwerty"}
                        """))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
  }

  @Test
  void initializesDefaultStatusesAndListsThem() throws Exception {
    mockMvc
        .perform(authenticated(get("/api/task_statuses")))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "5"))
        .andExpect(
            jsonPath(
                "$[*].slug",
                containsInAnyOrder("draft", "to_review", "to_be_fixed", "to_publish", "published")))
        .andExpect(jsonPath("$[0].createdAt").exists());

    mockMvc
        .perform(
            authenticated(
                get("/api/task_statuses")
                    .param("_start", "0")
                    .param("_end", "2")
                    .param("_sort", "slug")
                    .param("_order", "ASC")))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "5"))
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].slug").value("draft"));
  }

  @Test
  void restoresDefaultSlugWhenItsNameIsAlreadyUsed() {
    TaskStatus draft = repository.findBySlug("draft").orElseThrow();
    draft.setSlug("custom_draft");
    repository.saveAndFlush(draft);

    initializer.run();
    org.junit.jupiter.api.Assertions.assertEquals(
        "Draft", repository.findBySlug("custom_draft").orElseThrow().getName());
    org.junit.jupiter.api.Assertions.assertEquals(
        "Draft 2", repository.findBySlug("draft").orElseThrow().getName());
  }

  @Test
  void createsReadsUpdatesAndDeletesStatus() throws Exception {
    String body =
        objectMapper.writeValueAsString(Map.of("name", "In progress", "slug", "in_progress"));
    String created =
        mockMvc
            .perform(
                authenticated(post("/api/task_statuses"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("In progress"))
            .andExpect(jsonPath("$.slug").value("in_progress"))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long id = objectMapper.readTree(created).get("id").asLong();

    mockMvc
        .perform(authenticated(get("/api/task_statuses/" + id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.slug").value("in_progress"));

    mockMvc
        .perform(
            authenticated(put("/api/task_statuses/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Working\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Working"))
        .andExpect(jsonPath("$.slug").value("in_progress"));

    mockMvc
        .perform(authenticated(delete("/api/task_statuses/" + id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
    mockMvc
        .perform(authenticated(get("/api/task_statuses/" + id)))
        .andExpect(status().isNotFound());
  }

  @Test
  void rejectsInvalidAndDuplicateValues() throws Exception {
    for (String body :
        new String[] {
          "{\"name\":\"\",\"slug\":\"empty_name\"}",
          "{\"name\":\"Empty slug\",\"slug\":\"\"}",
          "{\"name\":\"Draft\",\"slug\":\"unique_slug\"}",
          "{\"name\":\"Unique name\",\"slug\":\"draft\"}"
        }) {
      mockMvc
          .perform(
              authenticated(post("/api/task_statuses"))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(body))
          .andExpect(status().isBadRequest());
    }
    Long id = repository.findBySlug("to_review").orElseThrow().getId();
    mockMvc
        .perform(
            authenticated(put("/api/task_statuses/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"slug\":\"draft\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void requiresAuthentication() throws Exception {
    Long id = repository.findBySlug("draft").orElseThrow().getId();
    mockMvc.perform(get("/api/task_statuses")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/task_statuses/" + id)).andExpect(status().isUnauthorized());
    mockMvc
        .perform(
            post("/api/task_statuses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New\",\"slug\":\"new\"}"))
        .andExpect(status().isUnauthorized());
    mockMvc
        .perform(
            put("/api/task_statuses/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Changed\"}"))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(delete("/api/task_statuses/" + id)).andExpect(status().isUnauthorized());
  }

  private MockHttpServletRequestBuilder authenticated(MockHttpServletRequestBuilder request) {
    return request.header("Authorization", "Bearer " + token);
  }
}
