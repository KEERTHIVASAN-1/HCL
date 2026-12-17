package com.hostelhub.controller;

import com.hostelhub.dto.AssistantChatRequest;
import com.hostelhub.dto.AssistantChatResponse;
import com.hostelhub.service.AssistantService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@Tag(name = "Assistant", description = "AI assistant chat")
@SecurityRequirement(name = "bearerAuth")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    @Operation(
            summary = "Send a message to the assistant",
            description = "Accepts a validated chat request and returns the assistant's reply."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assistant reply returned"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication is required"),
            @ApiResponse(responseCode = "502", description = "Assistant provider failed")
    })
    public AssistantChatResponse chat(@Valid @RequestBody AssistantChatRequest request) {
        return new AssistantChatResponse(assistantService.reply(request));
    }
}
