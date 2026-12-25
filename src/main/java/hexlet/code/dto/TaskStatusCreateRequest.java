package hexlet.code.dto;

import jakarta.validation.constraints.NotBlank;

public record TaskStatusCreateRequest(@NotBlank String name, @NotBlank String slug) {}
