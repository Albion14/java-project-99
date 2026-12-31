package hexlet.code.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.Hibernate;

@Entity
@Table(name = "tasks")
public class Task {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(name = "task_index", nullable = false)
  private Integer index;

  @Column(columnDefinition = "text")
  private String description;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private TaskStatus taskStatus;

  @ManyToOne(fetch = FetchType.LAZY)
  private User assignee;

  @ManyToMany
  @JoinTable(name = "task_labels")
  private Set<Label> labels = new LinkedHashSet<>();

  private LocalDateTime createdAt;

  protected Task() {}

  public Task(
      String name, Integer index, String description, TaskStatus taskStatus, User assignee) {
    this.name = name;
    this.index = index;
    this.description = description;
    this.taskStatus = taskStatus;
    this.assignee = assignee;
  }

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Integer getIndex() {
    return index;
  }

  public String getDescription() {
    return description;
  }

  public TaskStatus getTaskStatus() {
    return taskStatus;
  }

  public User getAssignee() {
    return assignee;
  }

  public Set<Label> getLabels() {
    return labels;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setIndex(Integer index) {
    this.index = index;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setTaskStatus(TaskStatus taskStatus) {
    this.taskStatus = taskStatus;
  }

  public void setAssignee(User assignee) {
    this.assignee = assignee;
  }

  public void setLabels(Set<Label> labels) {
    this.labels.clear();
    this.labels.addAll(labels);
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) {
      return false;
    }
    Task entity = (Task) other;
    return getId() != null && getId().equals(entity.getId());
  }

  @Override
  public int hashCode() {
    return Hibernate.getClass(this).hashCode();
  }
}
