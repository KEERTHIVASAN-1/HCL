package com.hostelhub.service;

import com.hostelhub.dto.AssistantChatMessage;
import com.hostelhub.dto.AssistantChatRequest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@Service
public class AssistantService {

    private static final String RESPONSES_URL = "https://api.openai.com/v1/responses";
    private static final String INSTRUCTIONS = """
            You are the HostelHub assistant. Give concise, helpful guidance about using a hostel
            management system. You cannot access live student, room, complaint, application, or
            payment records and cannot change anything in the application. Do not claim otherwise;
            direct users to the relevant page for current records. Never ask for passwords, API
            keys, or payment card details.
            """;

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    @Autowired
    public AssistantService(
            @Value("${OPENAI_API_KEY:}") String apiKey,
            @Value("${OPENAI_MODEL:gpt-4.1-mini}") String model
    ) {
        this(createRestClient(), apiKey, model);
    }

    AssistantService(RestClient restClient, String apiKey, String model) {
        this.restClient = restClient;
        this.apiKey = apiKey;
        this.model = model;
    }

    public String reply(AssistantChatRequest request) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The assistant is not configured. Set OPENAI_API_KEY on the backend."
            );
        }

        List<Map<String, String>> input = new ArrayList<>();
        if (request.history() != null) {
            for (AssistantChatMessage message : request.history()) {
                input.add(Map.of("role", message.role(), "content", message.content()));
            }
        }
        input.add(Map.of("role", "user", "content", request.message()));

        Map<String, Object> payload = Map.of(
                "model", model,
                "instructions", INSTRUCTIONS,
                "input", input,
                "max_output_tokens", 350,
                "store", false
        );

        JsonNode response;
        try {
            response = restClient.post()
                    .uri(RESPONSES_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(payload)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            if (status == 401 || status == 403) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "The assistant service credentials are invalid or unauthorized."
                );
            }
            if (status == 429) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "The assistant service is temporarily rate-limited."
                );
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The assistant service could not complete the request."
            );
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The assistant service could not be reached."
            );
        }

        String reply = extractReply(response);
        if (reply.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "The assistant service returned an empty response."
            );
        }
        return reply;
    }

    private String extractReply(JsonNode response) {
        if (response == null || !response.path("output").isArray()) {
            return "";
        }

        StringBuilder text = new StringBuilder();
        for (JsonNode item : response.path("output")) {
            for (JsonNode content : item.path("content")) {
                if ("output_text".equals(content.path("type").asText())) {
                    if (!text.isEmpty()) {
                        text.append('\n');
                    }
                    text.append(content.path("text").asText());
                }
            }
        }
        return text.toString().trim();
    }

    private static RestClient createRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(35));
        return RestClient.builder().requestFactory(requestFactory).build();
    }
}
