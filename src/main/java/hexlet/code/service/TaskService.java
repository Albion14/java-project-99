package hexlet.code.service;

import hexlet.code.dto.TaskCreateRequest;
import hexlet.code.dto.TaskResponse;
import hexlet.code.dto.TaskUpdateRequest;
import hexlet.code.model.Label;
import hexlet.code.model.Task;
import hexlet.code.model.TaskStatus;
import hexlet.code.model.User;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
  private final TaskRepository taskRepository;
  private final TaskStatusRepository statusRepository;
  private final UserRepository userRepository;
  private final LabelRepository labelRepository;

  public TaskService(
      TaskRepository taskRepository,
      TaskStatusRepository statusRepository,
      UserRepository userRepository,
      LabelRepository labelRepository) {
    this.taskRepository = taskRepository;
    this.statusRepository = statusRepository;
    this.userRepository = userRepository;
    this.labelRepository = labelRepository;
  }

  @Transactional(readOnly = true)
  public List<TaskResponse> findAll(Sort sort, List<Long> ids) {
    Set<Long> selectedIds = ids == null ? null : Set.copyOf(ids);
    return taskRepository.findAll(sort).stream()
        .filter(task -> selectedIds == null || selectedIds.contains(task.getId()))
        .map(TaskResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public TaskResponse findById(Long id) {
    return TaskResponse.from(getTask(id));
  }

  @Transactional
  public TaskResponse create(TaskCreateRequest request) {
    TaskStatus status = getStatus(request.status());
    User assignee = getAssignee(request.assigneeId());
    Integer index = request.index() == null ? nextIndex(status.getId()) : request.index();
    Task task = new Task(request.title(), index, request.content(), status, assignee);
    task.setLabels(getLabels(request.taskLabelIds()));
    return TaskResponse.from(taskRepository.saveAndFlush(task));
  }

  @Transactional
  public TaskResponse update(Long id, TaskUpdateRequest request) {
    Task task = getTask(id);
    if (request.title() != null) {
      if (request.title().isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title must not be blank");
      }
      task.setName(request.title());
    }
    if (request.index() != null) {
      task.setIndex(request.index());
    }
    if (request.hasContent()) {
      task.setDescription(request.content());
    }
    if (request.status() != null) {
      task.setTaskStatus(getStatus(request.status()));
    }
    if (request.hasAssignee()) {
      task.setAssignee(getAssignee(request.assigneeId()));
    }
    if (request.hasLabels()) {
      task.setLabels(getLabels(request.taskLabelIds()));
    }
    return TaskResponse.from(taskRepository.saveAndFlush(task));
  }

  @Transactional
  public TaskResponse delete(Long id) {
    Task task = getTask(id);
    TaskResponse response = TaskResponse.from(task);
    taskRepository.delete(task);
    return response;
  }

  private Task getTask(Long id) {
    return taskRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
  }

  private TaskStatus getStatus(String slug) {
    return statusRepository
        .findBySlug(slug)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown task status"));
  }

  private User getAssignee(Long id) {
    if (id == null) {
      return null;
    }
    return userRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown assignee"));
  }

  private Set<Label> getLabels(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return new LinkedHashSet<>();
    }
    if (ids.stream().anyMatch(id -> id == null)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid label");
    }
    Set<Long> uniqueIds = new LinkedHashSet<>(ids);
    List<Label> labels = labelRepository.findAllById(uniqueIds);
    if (labels.size() != uniqueIds.size()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown label");
    }
    return new LinkedHashSet<>(labels);
  }

  private int nextIndex(Long statusId) {
    return taskRepository
        .findFirstByTaskStatusIdOrderByIndexDesc(statusId)
        .map(task -> task.getIndex() + 1)
        .orElse(0);
  }
}
