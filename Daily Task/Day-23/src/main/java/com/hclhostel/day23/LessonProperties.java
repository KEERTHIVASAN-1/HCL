package com.hclhostel.day23;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lesson")
public record LessonProperties(String message, String profile) {
}
