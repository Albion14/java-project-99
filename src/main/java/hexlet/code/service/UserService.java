package hexlet.code.service;

import hexlet.code.dto.UserCreateRequest;
import hexlet.code.dto.UserResponse;
import hexlet.code.dto.UserUpdateRequest;
import hexlet.code.exception.InvalidReferenceException;
import hexlet.code.exception.ResourceInUseException;
import hexlet.code.exception.ResourceNotFoundException;
import hexlet.code.model.User;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
      user.setPassword(passwordEncoder.encode(request.password()));
    }

    return save(user);
  }

  @Transactional
  public UserResponse delete(Long id) {
    User user = getUser(id);
    if (taskRepository.existsByAssigneeId(id)) {
      throw new ResourceInUseException("User is assigned to a task");
    }
    UserResponse response = UserResponse.from(user);
    try {
      userRepository.delete(user);
      userRepository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw new ResourceInUseException("User is assigned to a task");
    }
    return response;
  }

  private User getUser(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
  }

  private void checkEmailAvailable(String email, Long id) {
    if (userRepository.findByEmail(email).filter(user -> !user.getId().equals(id)).isPresent()) {
      throw new InvalidReferenceException("Email is already in use");
    }
  }

  private UserResponse save(User user) {
    try {
      return UserResponse.from(userRepository.saveAndFlush(user));
    } catch (DataIntegrityViolationException exception) {
      throw new InvalidReferenceException("Email is already in use");
    }
  }
}
