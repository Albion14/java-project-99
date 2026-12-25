package hexlet.code.service;

import hexlet.code.dto.UserCreateRequest;
import hexlet.code.dto.UserResponse;
import hexlet.code.dto.UserUpdateRequest;
import hexlet.code.model.User;
import hexlet.code.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional(readOnly = true)
  public List<UserResponse> findAll(Sort sort, List<Long> ids) {
    Set<Long> selectedIds = ids == null ? null : Set.copyOf(ids);
    return userRepository.findAll(sort).stream()
        .filter(user -> selectedIds == null || selectedIds.contains(user.getId()))
        .map(UserResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public UserResponse findById(Long id) {
    return UserResponse.from(getUser(id));
  }

  @Transactional
  public UserResponse create(UserCreateRequest request) {
    User user =
        new User(
            request.firstName(),
            request.lastName(),
            request.email(),
            passwordEncoder.encode(request.password()));
    return UserResponse.from(userRepository.save(user));
  }

  @Transactional
  public UserResponse update(Long id, UserUpdateRequest request) {
    User user = getUser(id);

    if (request.email() != null) {
      if (request.email().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email must not be blank");
      }
      user.setEmail(request.email());
    }
    if (request.firstName() != null) {
      user.setFirstName(request.firstName());
    }
    if (request.lastName() != null) {
      user.setLastName(request.lastName());
    }
    if (request.password() != null) {
      if (request.password().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not be blank");
      }
      user.setPassword(passwordEncoder.encode(request.password()));
    }

    return UserResponse.from(userRepository.save(user));
  }

  @Transactional
  public UserResponse delete(Long id) {
    User user = getUser(id);
    UserResponse response = UserResponse.from(user);
    userRepository.delete(user);
    return response;
  }

  private User getUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }
}
