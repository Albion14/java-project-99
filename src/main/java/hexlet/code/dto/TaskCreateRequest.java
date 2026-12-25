package hexlet.code.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record TaskCreateRequest(
    Integer index,
    @JsonProperty("assignee_id") Long assigneeId,
    @NotBlank String title,
    String content,
    @NotBlank String status) {}
