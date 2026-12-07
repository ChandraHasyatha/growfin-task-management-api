package com.growfin.taskmanager.model;
public class Task {
    // Instance variables
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Long userId;
    // No-argument constructor
    public Task() {
    }
    // Parameterized constructor
    public Task(Long id, String title, String description,
                TaskStatus status, Long userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }
    // Getter for id
    public Long getId() {
        return id;
    }
    // Setter for id
    public void setId(Long id) {
        this.id = id;
    }
    // Getter for title
    public String getTitle() {
        return title;
    }
    // Setter for title
    public void setTitle(String title) {
        this.title = title;
    }
    // Getter for description
    public String getDescription() {
        return description;
    }
    // Setter for description
    public void setDescription(String description) {
        this.description = description;
    }
    // Getter for status
    public TaskStatus getStatus() {
        return status;
    }
    // Setter for status
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
    // Getter for userId
    public Long getUserId() {
        return userId;
    }
    // Setter for userId
    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
