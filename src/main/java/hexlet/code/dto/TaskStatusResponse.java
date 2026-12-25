package hexlet.code.dto;

import hexlet.code.model.TaskStatus;
import java.time.LocalDate;

public record TaskStatusResponse(Long id, String name, String slug, LocalDate createdAt) {
  public static TaskStatusResponse from(TaskStatus status) {
    return new TaskStatusResponse(
        status.getId(),
        status.getName(),
        status.getSlug(),
        status.getCreatedAt() == null ? null : status.getCreatedAt().toLocalDate());
  }
}
