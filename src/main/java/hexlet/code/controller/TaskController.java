package hexlet.code.controller;

import hexlet.code.dto.TaskCreateRequest;
import hexlet.code.dto.TaskResponse;
import hexlet.code.dto.TaskUpdateRequest;
import hexlet.code.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
@RequestMapping("/api/tasks")
public class TaskController {
  private static final Map<String, String> SORT_FIELDS =
      Map.of(
          "id", "id",
          "index", "index",
          "title", "name",
          "content", "description",
          "status", "taskStatus.slug",
          "assignee_id", "assignee.id",
          "createdAt", "createdAt");
  private final TaskService service;

  public TaskController(TaskService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<TaskResponse>> index(
      @RequestParam(name = "_start", defaultValue = "0") int start,
      @RequestParam(name = "_end", required = false) Integer end,
      @RequestParam(name = "_sort", defaultValue = "index") String sortField,
      @RequestParam(name = "_order", defaultValue = "ASC") String order,
      @RequestParam(name = "id", required = false) List<Long> ids) {
    if (start < 0 || (end != null && end < start) || !SORT_FIELDS.containsKey(sortField)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid list parameters");
    }
    Sort.Direction direction;
    try {
      direction = Sort.Direction.fromString(order);
    } catch (IllegalArgumentException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort order");
    }
    List<TaskResponse> tasks = service.findAll(Sort.by(direction, SORT_FIELDS.get(sortField)), ids);
    int from = Math.min(start, tasks.size());
    int to = end == null ? tasks.size() : Math.min(end, tasks.size());
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(tasks.size()))
        .body(tasks.subList(from, to));
  }

  @GetMapping("/{id}")
  public TaskResponse show(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskResponse create(@Valid @RequestBody TaskCreateRequest request) {
    return service.create(request);
  }

  @PutMapping("/{id}")
  public TaskResponse update(@PathVariable Long id, @RequestBody TaskUpdateRequest request) {
    return service.update(id, request);
  }

  @DeleteMapping("/{id}")
  public TaskResponse delete(@PathVariable Long id) {
    return service.delete(id);
  }
}
