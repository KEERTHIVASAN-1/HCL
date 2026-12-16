package com.hclhostel.day25;

public record TaskResponse(long id, String title, String description, TaskStatus status) {
    public static TaskResponse from(TaskRecord task) {
        return new TaskResponse(task.id(), task.title(), task.description(), task.status());
    }
}
