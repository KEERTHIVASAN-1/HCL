package com.hclhostel.day25;

public record CreateTaskRequest(String title, String description, TaskStatus status) {
}
