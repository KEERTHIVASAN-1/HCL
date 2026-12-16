package com.hclhostel.day23;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LessonController {
    private final GreetingService greetingService;
    private final LessonProperties properties;

    public LessonController(GreetingService greetingService, LessonProperties properties) {
        this.greetingService = greetingService;
        this.properties = properties;
    }

    @GetMapping("/api/lesson")
    public Map<String, String> lesson() {
        return Map.of(
                "message", greetingService.greet(),
                "profile", properties.profile());
    }
}
