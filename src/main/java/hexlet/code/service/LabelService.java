package hexlet.code.service;

import hexlet.code.dto.LabelResponse;
import hexlet.code.model.Label;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskRepository;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LabelService {
  private final LabelRepository repository;
  private final TaskRepository taskRepository;

  public LabelService(LabelRepository repository, TaskRepository taskRepository) {
    this.repository = repository;
    this.taskRepository = taskRepository;
  }

  @Transactional(readOnly = true)
  public List<LabelResponse> findAll(Sort sort, List<Long> ids) {
    Set<Long> selected = ids == null ? null : Set.copyOf(ids);
    return repository.findAll(sort).stream()
        .filter(label -> selected == null || selected.contains(label.getId()))
        .map(LabelResponse::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public LabelResponse findById(Long id) {
    return LabelResponse.from(getLabel(id));
  }

  @Transactional
  public LabelResponse create(String name) {
    checkUnique(name, null);
    return save(new Label(name));
  }

  @Transactional
  public LabelResponse update(Long id, String name) {
    Label label = getLabel(id);
    if (name != null) {
      if (name.isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must not be blank");
      }
      checkUnique(name, id);
      label.setName(name);
    }
    return save(label);
  }

  @Transactional
  public LabelResponse delete(Long id) {
    Label label = getLabel(id);
    if (taskRepository.existsByLabelsId(id)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Label is used by a task");
    }
    LabelResponse response = LabelResponse.from(label);
    try {
      repository.delete(label);
      repository.flush();
    } catch (DataIntegrityViolationException exception) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Label is used by a task");
    }
    return response;
  }

  private Label getLabel(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Label not found"));
  }

  private void checkUnique(String name, Long id) {
    if (repository.findByName(name).filter(label -> !label.getId().equals(id)).isPresent()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Label name must be unique");
    }
  }

  private LabelResponse save(Label label) {
    try {
      return LabelResponse.from(repository.saveAndFlush(label));
    } catch (DataIntegrityViolationException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Label name must be unique");
    }
  }
}
