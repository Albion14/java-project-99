package hexlet.code.repository;

import hexlet.code.model.Task;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
  boolean existsByAssigneeId(Long assigneeId);

  boolean existsByTaskStatusId(Long taskStatusId);

  boolean existsByLabelsId(Long labelId);

  Optional<Task> findFirstByTaskStatusIdOrderByIndexDesc(Long taskStatusId);
}
