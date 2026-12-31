package hexlet.code.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record TaskCreateRequest(
    Integer index,
    @JsonProperty("assignee_id") Long assigneeId,
    @NotBlank String title,
    String content,
    @NotBlank String status,
    List<@NotNull @Positive Long> taskLabelIds) {}
