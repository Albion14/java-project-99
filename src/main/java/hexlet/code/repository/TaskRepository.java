package hexlet.code.repository;

import hexlet.code.model.Task;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
  boolean existsByAssigneeId(Long assigneeId);

  boolean existsByTaskStatusId(Long taskStatusId);

  boolean existsByLabelsId(Long labelId);

  Optional<Task> findFirstByTaskStatusIdOrderByIndexDesc(Long taskStatusId);
}
