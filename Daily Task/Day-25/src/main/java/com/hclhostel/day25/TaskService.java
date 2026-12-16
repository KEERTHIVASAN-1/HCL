package com.hclhostel.day25;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
    private final ConcurrentHashMap<Long, TaskRecord> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public List<TaskRecord> findAll(TaskStatus status) {
        return tasks.values().stream()
                .filter(task -> status == null || task.status() == status)
                .sorted(Comparator.comparingLong(TaskRecord::id))
                .toList();
    }

    public TaskRecord findById(long id) {
        TaskRecord task = tasks.get(id);
        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task " + id + " was not found");
        }
        return task;
    }

    public TaskRecord create(CreateTaskRequest request) {
        long id = nextId.incrementAndGet();
        TaskStatus status = request.status() == null ? TaskStatus.OPEN : request.status();
        TaskRecord task = new TaskRecord(id, request.title(), request.description(), status);
        tasks.put(id, task);
        return task;
    }

    public TaskRecord replace(long id, ReplaceTaskRequest request) {
        if (!tasks.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task " + id + " was not found");
        }
        TaskRecord task = new TaskRecord(id, request.title(), request.description(), request.status());
        tasks.put(id, task);
        return task;
    }

    public TaskRecord updateStatus(long id, UpdateTaskStatusRequest request) {
        TaskRecord current = findById(id);
        TaskRecord updated = new TaskRecord(
                current.id(), current.title(), current.description(), request.status());
        tasks.put(id, updated);
        return updated;
    }

    public void delete(long id) {
        if (tasks.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task " + id + " was not found");
        }
    }
}
