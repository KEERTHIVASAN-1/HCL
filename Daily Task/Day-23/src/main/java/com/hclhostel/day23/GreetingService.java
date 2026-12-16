package com.hclhostel.day23;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Clock;
import java.time.LocalTime;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {
    private final Clock clock;
    private final LessonProperties properties;

    public GreetingService(Clock clock, LessonProperties properties) {
        this.clock = clock;
        this.properties = properties;
    }

    @PostConstruct
    void initialize() {
        System.out.println("GreetingService initialized");
    }

    @PreDestroy
    void destroy() {
        System.out.println("GreetingService destroyed");
    }

    public String greet() {
        return properties.message() + " at " + LocalTime.now(clock);
    }
}
