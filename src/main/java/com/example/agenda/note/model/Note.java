package com.example.agenda.note.model;

public class Note {

    private final Long id;
    private String title;
    private String content;
    private Long taskId;


    public Note(Long id, String title, String content, Long taskId) {
        if(title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if(taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        this.id = id;
        this.title = title;
        this.content = content;
        this.taskId = taskId;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
    public String getContent() {
        return content;
    }
    public Long getTaskId() {
        return taskId;
    }

    public void updateNote(String title, String content, Long taskId) {
        if(title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title;
        this.content = content;
        this.taskId = taskId;
    }

}
