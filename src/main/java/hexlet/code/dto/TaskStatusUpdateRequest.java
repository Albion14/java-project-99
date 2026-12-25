package hexlet.code.dto;

import jakarta.validation.constraints.Size;

public record TaskStatusUpdateRequest(@Size(min = 1) String name, @Size(min = 1) String slug) {}
