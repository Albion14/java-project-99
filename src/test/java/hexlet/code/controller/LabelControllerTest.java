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
import hexlet.code.repository.LabelRepository;
import hexlet.code.support.ControllerTestSupport;
import hexlet.code.support.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class LabelControllerTest extends ControllerTestSupport {
  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper mapper;
  @Autowired private LabelRepository labels;
  private String token;

  @BeforeEach
  void login() throws Exception {
    token =
        mockMvc
            .perform(
                post("/api/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestFixtures.login()))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
  }

  @Test
  void createsReadsUpdatesAndDeletesLabels() throws Exception {
    mockMvc
        .perform(auth(get("/api/labels")))
        .andExpect(status().isOk())
        .andExpect(header().string("X-Total-Count", "2"))
        .andExpect(jsonPath("$[*].name", containsInAnyOrder("feature", "bug")));
    String created =
        mockMvc
            .perform(
                auth(post("/api/labels"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(TestFixtures.label("documentation")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.createdAt").exists())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long id = mapper.readTree(created).get("id").asLong();
    mockMvc
        .perform(auth(get("/api/labels/" + id)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("documentation"));
    mockMvc
        .perform(
            auth(put("/api/labels/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content(TestFixtures.label("docs")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("docs"));
    mockMvc.perform(auth(delete("/api/labels/" + id))).andExpect(status().isOk());
    mockMvc.perform(auth(get("/api/labels/" + id))).andExpect(status().isNotFound());
  }

  @Test
  void validatesNamesAndRequiresAuthentication() throws Exception {
    for (String body :
        new String[] {
          "{}",
          "{\"name\":\"ab\"}",
          "{\"name\":\"bug\"}",
          mapper.writeValueAsString(java.util.Map.of("name", "a".repeat(1001)))
        }) {
      mockMvc
          .perform(auth(post("/api/labels")).contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isBadRequest());
    }
    Long id = labels.findByName("feature").orElseThrow().getId();
    mockMvc
        .perform(
            auth(put("/api/labels/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"bug\"}"))
        .andExpect(status().isBadRequest());
    mockMvc.perform(get("/api/labels")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/api/labels/" + id)).andExpect(status().isUnauthorized());
    mockMvc
        .perform(post("/api/labels").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mockMvc
        .perform(put("/api/labels/" + id).contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(delete("/api/labels/" + id)).andExpect(status().isUnauthorized());
  }

  @Test
  void managesTaskLabelsAndProtectsReferences() throws Exception {
    Long bug = labels.findByName("bug").orElseThrow().getId();
    Long feature = labels.findByName("feature").orElseThrow().getId();
    String created =
        mockMvc
            .perform(
                auth(post("/api/tasks"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"title\":\"Task\",\"status\":\"draft\",\"taskLabelIds\":["
                            + bug
                            + ","
                            + feature
                            + "]}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.taskLabelIds.length()").value(2))
            .andReturn()
            .getResponse()
            .getContentAsString();
    long taskId = mapper.readTree(created).get("id").asLong();
    mockMvc
        .perform(auth(get("/api/tasks/" + taskId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.taskLabelIds.length()").value(2));
    mockMvc.perform(auth(delete("/api/labels/" + bug))).andExpect(status().isConflict());
    mockMvc
        .perform(
            auth(put("/api/tasks/" + taskId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Changed\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.taskLabelIds.length()").value(2));
    mockMvc
        .perform(
            auth(put("/api/tasks/" + taskId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"taskLabelIds\":[-1]}"))
        .andExpect(status().isBadRequest());
    mockMvc
        .perform(
            auth(put("/api/tasks/" + taskId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"taskLabelIds\":[]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.taskLabelIds.length()").value(0));
    mockMvc.perform(auth(delete("/api/labels/" + bug))).andExpect(status().isOk());
    mockMvc
        .perform(
            auth(put("/api/tasks/" + taskId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"taskLabelIds\":[" + feature + "]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.taskLabelIds[0]").value(feature));
    mockMvc.perform(auth(delete("/api/labels/" + feature))).andExpect(status().isConflict());
    mockMvc
        .perform(
            auth(post("/api/tasks"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Task\",\"status\":\"draft\",\"taskLabelIds\":[-1]}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void exposesOpenApiDocumentation() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paths['/api/labels']").exists())
        .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());
    mockMvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
    mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
  }

  private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder request) {
    return request.header("Authorization", "Bearer " + token);
  }
}
