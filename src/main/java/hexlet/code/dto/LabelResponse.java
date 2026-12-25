package hexlet.code.dto;

import hexlet.code.model.Label;
import java.time.LocalDate;

public record LabelResponse(Long id, String name, LocalDate createdAt) {
  public static LabelResponse from(Label label) {
    return new LabelResponse(label.getId(), label.getName(), label.getCreatedAt().toLocalDate());
  }
}
