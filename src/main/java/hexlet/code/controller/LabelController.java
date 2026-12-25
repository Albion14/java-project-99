package hexlet.code.controller;

import hexlet.code.dto.LabelCreateRequest;
import hexlet.code.dto.LabelResponse;
import hexlet.code.dto.LabelUpdateRequest;
import hexlet.code.service.LabelService;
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
@RequestMapping("/api/labels")
public class LabelController {
  private static final Set<String> SORT_FIELDS = Set.of("id", "name", "createdAt");
  private final LabelService service;

  public LabelController(LabelService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<List<LabelResponse>> index(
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
    List<LabelResponse> labels = service.findAll(Sort.by(direction, sortField), ids);
    int from = Math.min(start, labels.size());
    int to = end == null ? labels.size() : Math.min(end, labels.size());
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(labels.size()))
        .body(labels.subList(from, to));
  }

  @GetMapping("/{id}")
  public LabelResponse show(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LabelResponse create(@Valid @RequestBody LabelCreateRequest request) {
    return service.create(request.name());
  }

  @PutMapping("/{id}")
  public LabelResponse update(
      @PathVariable Long id, @Valid @RequestBody LabelUpdateRequest request) {
    return service.update(id, request.name());
  }

  @DeleteMapping("/{id}")
  public LabelResponse delete(@PathVariable Long id) {
    return service.delete(id);
  }
}
