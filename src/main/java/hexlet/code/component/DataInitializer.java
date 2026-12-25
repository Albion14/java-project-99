package hexlet.code.component;

import hexlet.code.model.Label;
import hexlet.code.model.TaskStatus;
import hexlet.code.model.User;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
  private static final String ADMIN_EMAIL = "hexlet@example.com";
  private final UserRepository userRepository;
  private final TaskStatusRepository taskStatusRepository;
  private final PasswordEncoder passwordEncoder;
  private final LabelRepository labelRepository;

  public DataInitializer(
      UserRepository userRepository,
      TaskStatusRepository taskStatusRepository,
      PasswordEncoder passwordEncoder,
      LabelRepository labelRepository) {
    this.userRepository = userRepository;
    this.taskStatusRepository = taskStatusRepository;
    this.passwordEncoder = passwordEncoder;
    this.labelRepository = labelRepository;
  }

  @Override
  public void run(String... args) {
    for (String name : List.of("feature", "bug")) {
      if (labelRepository.findByName(name).isEmpty()) {
        labelRepository.save(new Label(name));
      }
    }
    if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
      userRepository.save(
          new User("Admin", "Hexlet", ADMIN_EMAIL, passwordEncoder.encode("qwerty")));
    }
    List<TaskStatus> defaults =
        List.of(
            new TaskStatus("Draft", "draft"),
            new TaskStatus("ToReview", "to_review"),
            new TaskStatus("ToBeFixed", "to_be_fixed"),
            new TaskStatus("ToPublish", "to_publish"),
            new TaskStatus("Published", "published"));
    for (TaskStatus status : defaults) {
      if (taskStatusRepository.findBySlug(status.getSlug()).isEmpty()) {
        String name = status.getName();
        int suffix = 2;
        while (taskStatusRepository.findByName(name).isPresent()) {
          name = status.getName() + " " + suffix++;
        }
        taskStatusRepository.save(new TaskStatus(name, status.getSlug()));
      }
    }
  }
}
