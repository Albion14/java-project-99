package hexlet.code.service;

import hexlet.code.dto.TaskStatusCreateRequest;
import hexlet.code.dto.TaskStatusResponse;
import hexlet.code.dto.TaskStatusUpdateRequest;
import hexlet.code.exception.InvalidReferenceException;
import hexlet.code.exception.ResourceInUseException;
import hexlet.code.exception.ResourceNotFoundException;
import hexlet.code.model.TaskStatus;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.TaskStatusRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskStatusService {
  private final TaskStatusRepository repository;
  private final TaskRepository taskRepository;

  public TaskStatusService(TaskStatusRepository repository, TaskRepository taskRepository) {
    this.repository = repository;
    this.taskRepository = taskRepository;
  }

  @Transactional(readOnly = true)
  public List<TaskStatusResponse> findAll(Sort sort, List<String> ids) {
    Set<String> selectedIds = ids == null ? null : Set.copyOf(ids);
    return repository.findAll(sort).stream()
        .filter(
            status ->
                selectedIds == null
                    || selectedIds.contains(status.getId().toString())
                    || selectedIds.contains(status.getSlug()))
        .map(TaskStatusResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public TaskStatusResponse findById(Long id) {
    return TaskStatusResponse.from(getStatus(id));
  }

  @Transactional
  public TaskStatusResponse create(TaskStatusCreateRequest request) {
    checkUnique(request.name(), request.slug(), null);
    return save(new TaskStatus(request.name(), request.slug()));
  }

  @Transactional
  public TaskStatusResponse update(Long id, TaskStatusUpdateRequest request) {
    TaskStatus status = getStatus(id);
    String name = request.name() == null ? status.getName() : request.name();
    String slug = request.slug() == null ? status.getSlug() : request.slug();
    checkUnique(name, slug, id);
    status.setName(name);
    status.setSlug(slug);
    return save(status);
  }

  @Transactional
  public TaskStatusResponse delete(Long id) {
    TaskStatus status = getStatus(id);
    if (taskRepository.existsByTaskStatusId(id)) {
      throw new ResourceInUseException("Status is used by a task");
    }
    TaskStatusResponse response = TaskStatusResponse.from(status);
    try {
      repository.delete(status);
      repository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw new ResourceInUseException("Status is used by a task");
    }
    return response;
  }

  private TaskStatus getStatus(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Task status not found"));
  }

  private void checkUnique(String name, String slug, Long id) {
    boolean duplicateName =
        repository.findByName(name).filter(status -> !status.getId().equals(id)).isPresent();
    boolean duplicateSlug =
        repository.findBySlug(slug).filter(status -> !status.getId().equals(id)).isPresent();
    if (duplicateName || duplicateSlug) {
      throw new InvalidReferenceException("Name and slug must be unique");
    }
  }

  private TaskStatusResponse save(TaskStatus status) {
    try {
      return TaskStatusResponse.from(repository.saveAndFlush(status));
    } catch (DataIntegrityViolationException exception) {
      throw new InvalidReferenceException("Name and slug must be unique");
    }
  }
}
