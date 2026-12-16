package com.hclhostel.day23;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;

@SpringBootApplication
@EnableConfigurationProperties(LessonProperties.class)
public class Day23Application {
    public static void main(String[] args) {
        SpringApplication.run(Day23Application.class, args);
    }

    @Bean
    CommandLineRunner showIoCExamples(
            GreetingService greetingService,
            ObjectProvider<PrototypeProbe> prototypeProvider,
            LessonProperties properties) {
        return args -> {
            PrototypeProbe first = prototypeProvider.getObject();
            PrototypeProbe second = prototypeProvider.getObject();
            System.out.println(greetingService.greet());
            System.out.println("Profile: " + properties.profile());
            System.out.println("Prototype instances differ: " + (first != second));
        };
    }
}
