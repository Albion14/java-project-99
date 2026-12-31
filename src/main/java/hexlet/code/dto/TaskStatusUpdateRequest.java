package hexlet.code.dto;

import jakarta.validation.constraints.Pattern;

public record TaskStatusUpdateRequest(
    @Pattern(regexp = "(?s).*\\S.*") String name, @Pattern(regexp = "(?s).*\\S.*") String slug) {}
