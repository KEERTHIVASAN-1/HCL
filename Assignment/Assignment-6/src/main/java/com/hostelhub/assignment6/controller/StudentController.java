package com.hostelhub.assignment6.controller;

import com.hostelhub.assignment6.dto.StudentPatchRequest;
import com.hostelhub.assignment6.dto.StudentRequest;
import com.hostelhub.assignment6.dto.StudentResponse;
import com.hostelhub.assignment6.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Student record management")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List students")
    public List<StudentResponse> getAll() {
        return studentService.getAll().stream().map(StudentResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student")
    public StudentResponse getById(@PathVariable Long id) {
        return StudentResponse.from(studentService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a student")
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse response = StudentResponse.from(studentService.create(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace editable student fields")
    public StudentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request
    ) {
        return StudentResponse.from(studentService.update(id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a student")
    public StudentResponse patch(
            @PathVariable Long id,
            @Valid @RequestBody StudentPatchRequest request
    ) {
        return StudentResponse.from(studentService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
