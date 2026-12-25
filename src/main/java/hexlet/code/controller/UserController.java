package hexlet.code.controller;

import hexlet.code.dto.UserCreateRequest;
import hexlet.code.dto.UserResponse;
import hexlet.code.dto.UserUpdateRequest;
import hexlet.code.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private static final Set<String> SORT_FIELDS =
      Set.of("id", "email", "firstName", "lastName", "createdAt", "updatedAt");
  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping
  public ResponseEntity<List<UserResponse>> index(
      @RequestParam(name = "_start", defaultValue = "0") int start,
      @RequestParam(name = "_end", required = false) Integer end,
      @RequestParam(name = "_sort", defaultValue = "id") String sortField,
      @RequestParam(name = "_order", defaultValue = "ASC") String order,
      @RequestParam(name = "id", required = false) List<Long> ids) {
    if (start < 0 || (end != null && end < start) || !SORT_FIELDS.contains(sortField)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid list parameters");
    }
    Sort.Direction direction;
    try {
      direction = Sort.Direction.fromString(order);
    } catch (IllegalArgumentException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort order");
    }
    List<UserResponse> users = userService.findAll(Sort.by(direction, sortField), ids);
    int from = Math.min(start, users.size());
    int to = end == null ? users.size() : Math.min(end, users.size());
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(users.size()))
        .body(users.subList(from, to));
  }

  @GetMapping("/{id}")
  public UserResponse show(@PathVariable Long id) {
    return userService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse create(@Valid @RequestBody UserCreateRequest request) {
    return userService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("#p0 == authentication.principal.id")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
    return userService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("#p0 == authentication.principal.id")
  public UserResponse delete(@PathVariable Long id) {
    return userService.delete(id);
  }
}
