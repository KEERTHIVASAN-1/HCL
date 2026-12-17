package com.hostelhub.controller;

import com.hostelhub.dto.HostelBlockRequest;
import com.hostelhub.dto.HostelBlockResponse;
import com.hostelhub.service.HostelBlockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/hostel-blocks")
@Tag(name = "Hostel blocks", description = "Hostel block lookup and administration")
@SecurityRequirement(name = "bearerAuth")
public class HostelBlockController {

    private final HostelBlockService hostelBlockService;

    public HostelBlockController(HostelBlockService hostelBlockService) {
        this.hostelBlockService = hostelBlockService;
    }

    @GetMapping
    @Operation(summary = "List hostel blocks")
    public List<HostelBlockResponse> getAll() {
        return hostelBlockService.getAll().stream()
                .map(HostelBlockResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a hostel block by ID")
    public HostelBlockResponse getById(@PathVariable Long id) {
        return HostelBlockResponse.from(hostelBlockService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a hostel block")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Hostel block created; Location identifies it"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "409", description = "Block code already exists")
    })
    public ResponseEntity<HostelBlockResponse> create(
            @Valid @RequestBody HostelBlockRequest request
    ) {
        HostelBlockResponse response = HostelBlockResponse.from(
                hostelBlockService.create(request.toEntity())
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a hostel block")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hostel block updated"),
            @ApiResponse(responseCode = "404", description = "Hostel block does not exist"),
            @ApiResponse(responseCode = "409", description = "Block code already exists")
    })
    public HostelBlockResponse update(
            @PathVariable Long id,
            @Valid @RequestBody HostelBlockRequest request
    ) {
        return HostelBlockResponse.from(
                hostelBlockService.update(id, request.toEntity())
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a hostel block")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Hostel block deleted"),
            @ApiResponse(responseCode = "404", description = "Hostel block does not exist"),
            @ApiResponse(responseCode = "409", description = "Block still contains rooms")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hostelBlockService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
