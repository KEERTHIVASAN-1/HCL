package com.hostelhub.controller;

import com.hostelhub.dto.StudentRequest;
import com.hostelhub.dto.StudentResponse;
import com.hostelhub.service.StudentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public List<StudentResponse> getAll() {
        return studentService.getAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return StudentResponse.from(studentService.getById(id));
    }

    @PutMapping("/{studentId}/room/{roomId}")
    public StudentResponse assignRoom(
            @PathVariable Long studentId,
            @PathVariable Long roomId
    ) {
        return StudentResponse.from(studentService.assignRoom(studentId, roomId));
    }

    @DeleteMapping("/{studentId}/room")
    public ResponseEntity<Void> vacateRoom(@PathVariable Long studentId) {
        studentService.vacateRoom(studentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse response = StudentResponse.from(
                studentService.create(request.toEntity(), request.roomId())
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public StudentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request
    ) {
        return StudentResponse.from(
                studentService.update(id, request.toEntity(), request.roomId())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
