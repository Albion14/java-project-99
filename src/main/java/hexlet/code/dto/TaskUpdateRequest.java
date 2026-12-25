package hexlet.code.dto;

import com.fasterxml.jackson.annotation.JsonSetter;

public class TaskUpdateRequest {
  private Integer index;
  private Long assigneeId;
  private String title;
  private String content;
  private String status;
  private boolean assigneePresent;
  private boolean contentPresent;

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
