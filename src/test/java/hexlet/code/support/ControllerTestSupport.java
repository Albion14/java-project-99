package hexlet.code.support;

import hexlet.code.component.DataInitializer;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class ControllerTestSupport {
  @Autowired private TaskRepository tasks;
  @Autowired private LabelRepository labels;
  @Autowired private TaskStatusRepository statuses;
  @Autowired private UserRepository users;
  @Autowired private DataInitializer initializer;

  @BeforeEach
  void resetDatabase() {
    tasks.deleteAll();
    tasks.flush();
    labels.deleteAll();
    statuses.deleteAll();
    users.deleteAll();
    initializer.run();
  }
}
