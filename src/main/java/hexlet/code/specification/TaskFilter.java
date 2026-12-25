package hexlet.code.specification;

import hexlet.code.model.Label;
import hexlet.code.model.Task;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public record TaskFilter(
    String titleCont, Long assigneeId, String status, Long labelId, List<Long> ids) {
  public Specification<Task> toSpecification() {
    return (root, query, builder) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (titleCont != null && !titleCont.isBlank()) {
        String escaped =
            titleCont
                .toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        predicates.add(builder.like(builder.lower(root.get("name")), "%" + escaped + "%", '!'));
      }
      if (assigneeId != null) {
        predicates.add(builder.equal(root.get("assignee").get("id"), assigneeId));
      }
      if (status != null && !status.isBlank()) {
        predicates.add(builder.equal(root.get("taskStatus").get("slug"), status));
      }
      if (labelId != null) {
        Subquery<Long> matchingTasks = query.subquery(Long.class);
        Root<Task> task = matchingTasks.from(Task.class);
        Join<Task, Label> label = task.join("labels");
        matchingTasks.select(task.get("id")).where(builder.equal(label.get("id"), labelId));
        predicates.add(root.get("id").in(matchingTasks));
      }
      if (ids != null) {
        predicates.add(ids.isEmpty() ? builder.disjunction() : root.get("id").in(ids));
      }
      return builder.and(predicates.toArray(Predicate[]::new));
    };
  }
}
