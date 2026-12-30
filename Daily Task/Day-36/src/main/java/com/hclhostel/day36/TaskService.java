package com.hclhostel.day36;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Task create(CreateTaskRequest request) {
        return repository.save(new Task(request.title(), request.description()));
    }
}
