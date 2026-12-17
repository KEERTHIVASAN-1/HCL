package com.hostelhub.controller;

import com.hostelhub.dto.RoomRequest;
import com.hostelhub.dto.RoomResponse;
import com.hostelhub.dto.StudentResponse;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.entity.Room;
import com.hostelhub.security.AuthPrincipal;
import com.hostelhub.service.HostelBlockService;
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
import org.springframework.util.StringUtils;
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
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Room inventory, occupancy, and assignments")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    private final RoomService roomService;
    private final HostelBlockService hostelBlockService;
    private final StudentService studentService;

    public RoomController(
            RoomService roomService,
            HostelBlockService hostelBlockService,
            StudentService studentService
    ) {
        this.roomService = roomService;
        this.hostelBlockService = hostelBlockService;
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List rooms", description = "Includes each room's block and occupancy information.")
    public List<RoomResponse> getAll() {
        return roomService.getAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/available")
    @Operation(summary = "List rooms with available capacity")
    public List<RoomResponse> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a room by ID")
    public RoomResponse getById(@PathVariable Long id) {
        return toResponse(roomService.getById(id));
    }

    @GetMapping("/{roomId}/students")
    @Operation(
            summary = "List students assigned to a room",
            description = "Students may access only their own assigned room; administrators and wardens may access any room."
    )
    public List<StudentResponse> getStudentsByRoomId(
            @PathVariable Long roomId,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        Room room = roomService.getById(roomId);
        Long studentId = principal == null ? null : principal.studentScopeOrNull();
        if (studentId != null) {
            Room assignedRoom = studentService.getById(studentId).getRoom();
            if (assignedRoom == null || !roomId.equals(assignedRoom.getId())) {
                throw new ResourceNotFoundException("Room with ID " + roomId + " was not found.");
            }
        }
        return roomService.getStudentsByRoomId(room.getId()).stream()
                .map(StudentResponse::from)
                .toList();
    }

    @GetMapping("/block/{blockId}")
    @Operation(summary = "List rooms in a hostel block")
    public List<RoomResponse> getByHostelBlockId(@PathVariable Long blockId) {
        return roomService.getByHostelBlockId(blockId).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    @Operation(
            summary = "Create a room",
            description = "Supply hostelBlockId or the matching block code in the block field."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Room created; Location identifies it"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Hostel block does not exist"),
            @ApiResponse(responseCode = "409", description = "Room number already exists in this block")
    })
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody RoomRequest request) {
        Long hostelBlockId = resolveHostelBlockId(request);
        RoomResponse response = toResponse(
                roomService.create(request.toEntity(), hostelBlockId)
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a room")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Room or hostel block does not exist"),
            @ApiResponse(responseCode = "409", description = "Room number or capacity conflicts with current data")
    })
    public RoomResponse update(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request
    ) {
        Long hostelBlockId = resolveHostelBlockId(request);
        return toResponse(roomService.update(id, request.toEntity(), hostelBlockId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a room")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Room deleted"),
            @ApiResponse(responseCode = "404", description = "Room does not exist"),
            @ApiResponse(responseCode = "409", description = "Room still has assigned students")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long resolveHostelBlockId(RoomRequest request) {
        Long hostelBlockId = request.hostelBlockId();
        if (!StringUtils.hasText(request.block())) {
            if (hostelBlockId == null) {
                throw new IllegalArgumentException(
                        "Provide either hostelBlockId or a hostel block code in 'block'."
                );
            }
            return hostelBlockId;
        }

        Long blockIdFromCode = hostelBlockService.getByCode(request.block().trim()).getId();
        if (hostelBlockId != null && !hostelBlockId.equals(blockIdFromCode)) {
            throw new IllegalArgumentException(
                    "'hostelBlockId' and 'block' refer to different hostel blocks."
            );
        }
        return blockIdFromCode;
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.from(room, roomService.getOccupancyCount(room.getId()));
    }
}
