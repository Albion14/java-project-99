package hexlet.code.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;

public class TaskUpdateRequest {
  private Integer index;
  private Long assigneeId;

  @Pattern(regexp = "(?s).*\\S.*")
  private String title;

  private String content;

  @Pattern(regexp = "(?s).*\\S.*")
  private String status;

  private boolean assigneePresent;
  private boolean contentPresent;
  private List<@NotNull @Positive Long> taskLabelIds;
  private boolean labelsPresent;

  public void setTaskLabelIds(List<Long> taskLabelIds) {
    this.taskLabelIds = taskLabelIds;
    labelsPresent = true;
  }

  public List<Long> taskLabelIds() {
    return taskLabelIds;
  }

  public boolean hasLabels() {
    return labelsPresent;
  }

  public void setIndex(Integer index) {
    this.index = index;
  }

  @JsonSetter("assignee_id")
  public void setAssigneeId(Long assigneeId) {
    this.assigneeId = assigneeId;
    assigneePresent = true;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setContent(String content) {
    this.content = content;
    contentPresent = true;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Integer index() {
    return index;
  }

  public Long assigneeId() {
    return assigneeId;
  }

  public String title() {
    return title;
  }

  public String content() {
    return content;
  }

  public String status() {
    return status;
  }

  public boolean hasAssignee() {
    return assigneePresent;
  }

  public boolean hasContent() {
    return contentPresent;
  }
}
