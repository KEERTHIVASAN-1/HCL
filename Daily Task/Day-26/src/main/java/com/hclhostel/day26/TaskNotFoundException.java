package com.hclhostel.day26;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(long id) {
        super("Task " + id + " was not found");
    }
}
