package hexlet.code.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LabelUpdateRequest(
    @Size(min = 3, max = 1000) @Pattern(regexp = "(?s).*\\S.*") String name) {}
