package hexlet.code.dto;

import hexlet.code.model.User;
import java.time.LocalDate;

public record UserResponse(
        Long id, String email, String firstName, String lastName, LocalDate createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getCreatedAt() == null ? null : user.getCreatedAt().toLocalDate());
    }
}
