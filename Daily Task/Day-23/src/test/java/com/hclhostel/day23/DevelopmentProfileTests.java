package com.hclhostel.day23;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("development")
class DevelopmentProfileTests {
    @Autowired
    private LessonProperties properties;

    @Test
    void loadsProfileSpecificYamlSettings() {
        assertEquals("development", properties.profile());
        assertEquals("Development profile is active", properties.message());
    }
}
