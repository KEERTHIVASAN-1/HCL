package com.hclhostel.day26;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final ConcurrentHashMap<Long, TaskResponse> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<TaskResponse> findAll() {
        return tasks.values().stream()
                .sorted((first, second) -> Long.compare(first.id(), second.id()))
                .toList();
    }

    public TaskResponse findById(long id) {
        TaskResponse task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    public TaskResponse create(CreateTaskRequest request) {
        long id = nextId.incrementAndGet();
        TaskResponse task = new TaskResponse(id, request.title(), request.description());
        tasks.put(id, task);
        return task;
    }
}
