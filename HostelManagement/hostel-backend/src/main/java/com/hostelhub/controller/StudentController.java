package com.hostelhub.controller;

import com.hostelhub.dto.StudentRequest;
import com.hostelhub.dto.StudentResponse;
import com.hostelhub.dto.RoomResponse;
import com.hostelhub.entity.Room;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.RoomService;
import com.hostelhub.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
@Tag(name = "Students", description = "Student records and room assignments")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;
    private final RoomService roomService;

    public StudentController(StudentService studentService, RoomService roomService) {
        this.studentService = studentService;
        this.roomService = roomService;
    }

    @GetMapping
    @Operation(summary = "List students", description = "Available to administrators and wardens.")
    public List<StudentResponse> getAll() {
        return studentService.getAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student", description = "Returns one student by ID.")
    public StudentResponse getById(@PathVariable Long id) {
        return StudentResponse.from(studentService.getById(id));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the signed-in student")
    public StudentResponse getCurrentStudent(
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return StudentResponse.from(studentService.getById(principal.studentScopeOrNull()));
    }

    @GetMapping("/me/room")
    @Operation(summary = "Get the signed-in student's assigned room")
    public ResponseEntity<RoomResponse> getCurrentRoom(
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        Room assignedRoom = studentService.getById(principal.studentScopeOrNull()).getRoom();
        if (assignedRoom == null) {
            return ResponseEntity.noContent().build();
        }
        Room room = roomService.getById(assignedRoom.getId());
        return ResponseEntity.ok(
                RoomResponse.from(room, roomService.getOccupancyCount(room.getId()))
        );
    }

    @PutMapping("/{studentId}/room/{roomId}")
    @Operation(summary = "Assign a student to a room")
    public StudentResponse assignRoom(
            @PathVariable Long studentId,
            @PathVariable Long roomId
    ) {
        return StudentResponse.from(studentService.assignRoom(studentId, roomId));
    }

    @DeleteMapping("/{studentId}/room")
    @Operation(summary = "Remove a student's room assignment")
    @ApiResponse(responseCode = "204", description = "Room assignment removed")
    public ResponseEntity<Void> vacateRoom(@PathVariable Long studentId) {
        studentService.vacateRoom(studentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @Operation(
            summary = "Create a student",
            description = "Accepts a validated StudentRequest and returns the StudentResponse."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created; Location identifies it"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Student number, email, or room capacity conflicts")
    })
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
    @Operation(summary = "Update a student", description = "Replaces the student's editable fields.")
    public StudentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request
    ) {
        return StudentResponse.from(
                studentService.update(id, request.toEntity(), request.roomId())
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student does not exist")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
