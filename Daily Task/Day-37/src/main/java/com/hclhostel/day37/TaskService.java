package com.hclhostel.day37;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    public String create(String title) {
        log.info("Creating task titleLength={}", title.length());
        if (title.isBlank()) {
            log.warn("Task creation rejected reason=blank-title");
            throw new IllegalArgumentException("title is required");
        }
        log.info("Task created taskId={}", 42);
        return "created";
    }
}
