package com.hclhostel.day37;
import org.springframework.web.bind.annotation.*;
@RestController
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service) { this.service = service; }
    @PostMapping("/tasks")
    public String create(@RequestParam String title) { return service.create(title); }
}
