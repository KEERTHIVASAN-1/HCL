package com.hclhostel.day25;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class TaskServiceTest {
    private final TaskService taskService = new TaskService();

    @Test
    void createsAndFiltersTasksByStatus() {
        taskService.create(new CreateTaskRequest("Write API", "Create endpoints", TaskStatus.OPEN));
        taskService.create(new CreateTaskRequest("Test API", "Exercise endpoints", TaskStatus.DONE));

        assertEquals(1, taskService.findAll(TaskStatus.OPEN).size());
        assertEquals(2, taskService.findAll(null).size());
    }

    @Test
    void replacementKeepsResourceIdAndMissingResourcesReturnNotFound() {
        TaskRecord created = taskService.create(
                new CreateTaskRequest("Write API", "Create endpoints", TaskStatus.OPEN));
        TaskRecord replaced = taskService.replace(
                created.id(), new ReplaceTaskRequest("Review API", "Check design", TaskStatus.DONE));

        assertEquals(created.id(), replaced.id());
        assertEquals("Review API", replaced.title());
        assertThrows(ResponseStatusException.class, () -> taskService.findById(999));
    }
}
