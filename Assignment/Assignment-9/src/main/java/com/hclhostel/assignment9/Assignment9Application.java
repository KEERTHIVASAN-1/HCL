package com.hclhostel.assignment9;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@SpringBootApplication
public class Assignment9Application {
    public static void main(String[] args) {
        SpringApplication.run(Assignment9Application.class, args);
    }
}

@RestController
class TaskController {
    private final TaskService service;
    TaskController(TaskService service) { this.service = service; }

    @PostMapping("/tasks")
    String create(@RequestParam String title) {
        return service.create(title);
    }
}

@Service
class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    String create(String title) {
        log.info("Task create requested titleLength={}",
            title == null ? 0 : title.length());
        if (title == null || title.isBlank()) {
            log.warn("Task create rejected reason=blank-title");
            throw new IllegalArgumentException("title is required");
        }
        log.info("Task created taskId={}", 42);
        return "created";
    }
}

@Component
class TraceFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        String traceId = ((HttpServletRequest) request).getHeader("X-Trace-ID");
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
        }
        MDC.put("traceId", traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}

@Configuration
class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/actuator/**").authenticated()
                .anyRequest().permitAll())
            .httpBasic(basic -> {})
            .build();
    }
}
