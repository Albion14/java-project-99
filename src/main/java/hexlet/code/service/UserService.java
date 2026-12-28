package hexlet.code.service;

import hexlet.code.dto.UserCreateRequest;
import hexlet.code.dto.UserResponse;
import hexlet.code.dto.UserUpdateRequest;
import hexlet.code.model.User;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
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
  private final TaskRepository taskRepository;

  public UserService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      TaskRepository taskRepository) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.taskRepository = taskRepository;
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
    checkEmailAvailable(request.email(), null);
    User user =
        new User(
            request.firstName(),
            request.lastName(),
            request.email(),
            passwordEncoder.encode(request.password()));
    return save(user);
  }

  @Transactional
  public UserResponse update(Long id, UserUpdateRequest request) {
    User user = getUser(id);

    if (request.email() != null) {
      if (request.email().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email must not be blank");
      }
      checkEmailAvailable(request.email(), id);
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

    return save(user);
  }

  @Transactional
  public UserResponse delete(Long id) {
    User user = getUser(id);
    if (taskRepository.existsByAssigneeId(id)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "User is assigned to a task");
    }
    UserResponse response = UserResponse.from(user);
    try {
      userRepository.delete(user);
      userRepository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "User is assigned to a task");
    }
    return response;
  }

  private User getUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }

  private void checkEmailAvailable(String email, Long id) {
    if (userRepository.findByEmail(email).filter(user -> !user.getId().equals(id)).isPresent()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already in use");
    }
  }

  private UserResponse save(User user) {
    try {
      return UserResponse.from(userRepository.saveAndFlush(user));
    } catch (DataIntegrityViolationException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already in use");
    }
  }
}
