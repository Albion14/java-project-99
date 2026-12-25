package hexlet.code.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import hexlet.code.model.Task;
import java.time.LocalDate;
import java.util.List;

public record TaskResponse(
    Long id,
    Integer index,
    LocalDate createdAt,
    @JsonProperty("assignee_id") Long assigneeId,
    String title,
    String content,
    String status,
    List<Long> taskLabelIds) {
  public static TaskResponse from(Task task) {
    return new TaskResponse(
        task.getId(),
        task.getIndex(),
        task.getCreatedAt().toLocalDate(),
        task.getAssignee() == null ? null : task.getAssignee().getId(),
        task.getName(),
        task.getDescription(),
        task.getTaskStatus().getSlug(),
        task.getLabels().stream().map(label -> label.getId()).sorted().toList());
  }
}
