package com.hclhostel.day23;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Day23ApplicationTests {
    @Autowired
    private ObjectProvider<PrototypeProbe> prototypeProvider;

    @Autowired
    private GreetingService greetingService;

    @Test
    void createsIndependentPrototypeBeansAndInjectsSingletonService() {
        assertNotSame(prototypeProvider.getObject(), prototypeProvider.getObject());
        assertTrue(greetingService.greet().contains("Welcome to the Spring Core and Boot lesson"));
    }
}
