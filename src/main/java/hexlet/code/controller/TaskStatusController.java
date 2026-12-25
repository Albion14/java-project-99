package hexlet.code.controller;

import hexlet.code.dto.TaskStatusCreateRequest;
import hexlet.code.dto.TaskStatusResponse;
import hexlet.code.dto.TaskStatusUpdateRequest;
import hexlet.code.service.TaskStatusService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/task_statuses")
public class TaskStatusController {
  private static final Set<String> SORT_FIELDS = Set.of("id", "name", "slug", "createdAt");
  private final TaskStatusService service;

  public TaskStatusController(TaskStatusService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<TaskStatusResponse>> index(
      @RequestParam(name = "_start", defaultValue = "0") int start,
      @RequestParam(name = "_end", required = false) Integer end,
      @RequestParam(name = "_sort", defaultValue = "id") String sortField,
      @RequestParam(name = "_order", defaultValue = "ASC") String order,
      @RequestParam(name = "id", required = false) List<String> ids) {
    if (start < 0 || (end != null && end < start) || !SORT_FIELDS.contains(sortField)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid list parameters");
    }
    Sort.Direction direction;
    try {
      direction = Sort.Direction.fromString(order);
    } catch (IllegalArgumentException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort order");
    }
    List<TaskStatusResponse> statuses = service.findAll(Sort.by(direction, sortField), ids);
    int from = Math.min(start, statuses.size());
    int to = end == null ? statuses.size() : Math.min(end, statuses.size());
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(statuses.size()))
        .body(statuses.subList(from, to));
  }

  @GetMapping("/{id}")
  public TaskStatusResponse show(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskStatusResponse create(@Valid @RequestBody TaskStatusCreateRequest request) {
    return service.create(request);
  }

  @PutMapping("/{id}")
  public TaskStatusResponse update(
      @PathVariable Long id, @Valid @RequestBody TaskStatusUpdateRequest request) {
    return service.update(id, request);
  }

  @DeleteMapping("/{id}")
  public TaskStatusResponse delete(@PathVariable Long id) {
    return service.delete(id);
  }
}
