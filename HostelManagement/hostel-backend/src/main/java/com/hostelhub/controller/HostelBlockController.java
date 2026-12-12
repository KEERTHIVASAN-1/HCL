package com.hostelhub.controller;

import com.hostelhub.dto.HostelBlockRequest;
import com.hostelhub.dto.HostelBlockResponse;
import com.hostelhub.service.HostelBlockService;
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
public class HostelBlockController {

    private final HostelBlockService hostelBlockService;

    public HostelBlockController(HostelBlockService hostelBlockService) {
        this.hostelBlockService = hostelBlockService;
    }

    @GetMapping
    public List<HostelBlockResponse> getAll() {
        return hostelBlockService.getAll().stream()
                .map(HostelBlockResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public HostelBlockResponse getById(@PathVariable Long id) {
        return HostelBlockResponse.from(hostelBlockService.getById(id));
    }

    @PostMapping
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
    public HostelBlockResponse update(
            @PathVariable Long id,
            @Valid @RequestBody HostelBlockRequest request
    ) {
        return HostelBlockResponse.from(
                hostelBlockService.update(id, request.toEntity())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hostelBlockService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
