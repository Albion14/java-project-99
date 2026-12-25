package hexlet.code.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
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
class TaskControllerTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper mapper;
  @Autowired private UserRepository users;
  @Autowired private TaskStatusRepository statuses;
  @Autowired private LabelRepository labels;
  private String token;
  private Long userId;

  @BeforeEach
  void login() throws Exception {
    userId = users.findByEmail("hexlet@example.com").orElseThrow().getId();
    token =
        mockMvc
            .perform(
                post("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"hexlet@example.com\",\"password\":\"qwerty\"}"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
  }

  @Test
  void createsReadsUpdatesAndDeletesTasks() throws Exception {
    String body =
        """
        {"index":12,"assignee_id":%d,"title":"Test title","content":"Test content","status":"draft"}
        """
            .formatted(userId);
    String created =
        mockMvc
            .perform(auth(post("/api/tasks")).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Test title"))
            .andExpect(jsonPath("$.content").value("Test content"))
            .andExpect(jsonPath("$.status").value("draft"))
            .andExpect(jsonPath("$.assignee_id").value(userId))
            .andExpect(jsonPath("$.index").value(12))
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long id = mapper.readTree(created).get("id").asLong();

    mockMvc
        .perform(auth(get("/api/tasks/" + id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
    mockMvc
        .perform(
            auth(
                get("/api/tasks")
                    .param("_start", "0")
                    .param("_end", "1")
                    .param("_sort", "index")
                    .param("_order", "ASC")))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "1"))
        .andExpect(jsonPath("$[0].id").value(id));

    mockMvc
        .perform(
            auth(put("/api/tasks/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New title\",\"status\":\"to_review\",\"index\":8}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("New title"))
        .andExpect(jsonPath("$.status").value("to_review"))
        .andExpect(jsonPath("$.index").value(8))
        .andExpect(jsonPath("$.content").value("Test content"))
        .andExpect(jsonPath("$.assignee_id").value(userId));

    mockMvc
        .perform(
            auth(put("/api/tasks/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"assignee_id\":null,\"content\":null}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.assignee_id").isEmpty())
        .andExpect(jsonPath("$.content").isEmpty());
    mockMvc
        .perform(auth(delete("/api/tasks/" + id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
    mockMvc.perform(auth(get("/api/tasks/" + id))).andExpect(status().isNotFound());
  }

  @Test
  void rejectsInvalidDataAndProtectsReferencedRecords() throws Exception {
    for (String body :
        new String[] {
          "{\"title\":\"\",\"status\":\"draft\"}",
          "{\"title\":\"Task\"}",
          "{\"title\":\"Task\",\"status\":\"missing\"}",
          "{\"title\":\"Task\",\"status\":\"draft\",\"assignee_id\":-1}"
        }) {
      mockMvc
          .perform(auth(post("/api/tasks")).contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isBadRequest());
    }
    String created =
        mockMvc
            .perform(
                auth(post("/api/tasks"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"title\":\"Task\",\"status\":\"draft\",\"assignee_id\":" + userId + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.index").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long id = mapper.readTree(created).get("id").asLong();
    mockMvc
        .perform(
            auth(put("/api/tasks/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\"}"))
        .andExpect(status().isBadRequest());
    mockMvc
        .perform(
            auth(put("/api/tasks/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"missing\"}"))
        .andExpect(status().isBadRequest());
    mockMvc.perform(auth(delete("/api/users/" + userId))).andExpect(status().isConflict());
    Long statusId = statuses.findBySlug("draft").orElseThrow().getId();
    mockMvc
        .perform(auth(delete("/api/task_statuses/" + statusId)))
        .andExpect(status().isConflict());
    mockMvc
        .perform(auth(get("/api/task_statuses")).param("id", "draft"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "1"))
        .andExpect(jsonPath("$[0].slug").value("draft"));
  }

  @Test
  void filtersTasksByTitleAssigneeStatusAndLabel() throws Exception {
    Long bug = labels.findByName("bug").orElseThrow().getId();
    Long feature = labels.findByName("feature").orElseThrow().getId();
    long matching = createTask("Create new version", "to_be_fixed", userId, bug + "," + feature);
    createTask("Create release notes", "draft", userId, feature.toString());
    createTask("Fix build", "to_be_fixed", null, bug.toString());
    createTask("Create 100%_done!", "draft", null, "");

    mockMvc
        .perform(auth(get("/api/tasks")).param("titleCont", "cReAtE"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "3"))
        .andExpect(jsonPath("$.length()").value(3));
    mockMvc
        .perform(auth(get("/api/tasks")).param("assigneeId", userId.toString()))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "2"));
    mockMvc
        .perform(auth(get("/api/tasks")).param("status", "to_be_fixed"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "2"));
    mockMvc
        .perform(auth(get("/api/tasks")).param("labelId", bug.toString()))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "2"));
    mockMvc
        .perform(
            auth(get("/api/tasks"))
                .param("titleCont", "create")
                .param("assigneeId", userId.toString())
                .param("status", "to_be_fixed")
                .param("labelId", bug.toString())
                .param("_start", "0")
                .param("_end", "1"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "1"))
        .andExpect(jsonPath("$[0].id").value(matching));
    mockMvc
        .perform(auth(get("/api/tasks")).param("titleCont", "%_done!"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "1"));
    mockMvc
        .perform(auth(get("/api/tasks")).param("labelId", "-1"))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "0"))
        .andExpect(jsonPath("$.length()").value(0));
    mockMvc
        .perform(auth(get("/api/tasks")).param("assigneeId", "invalid"))
        .andExpect(status().isBadRequest());
  }

  private long createTask(String title, String taskStatus, Long assignee, String labelIds)
      throws Exception {
    String body =
        """
        {"title":"%s","status":"%s","assignee_id":%s,"taskLabelIds":[%s]}
        """
            .formatted(title, taskStatus, assignee, labelIds);
    String created =
        mockMvc
            .perform(auth(post("/api/tasks")).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return mapper.readTree(created).get("id").asLong();
  }

  @Test
  void requiresAuthentication() throws Exception {
    mockMvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/tasks/1")).andExpect(status().isUnauthorized());
    mockMvc
        .perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mockMvc
        .perform(put("/api/tasks/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(delete("/api/tasks/1")).andExpect(status().isUnauthorized());
  }

  private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request) {
    return request.header("Authorization", "Bearer " + token);
  }
}
