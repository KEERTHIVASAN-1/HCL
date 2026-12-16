package com.hostelhub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.hostelhub.dto.AssistantChatRequest;
import com.hostelhub.dto.ApiErrorResponse;
import com.hostelhub.exception.GlobalExceptionHandler;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

class AssistantServiceTest {

    @Test
    void sendsPromptToOpenAiAndReturnsGeneratedText() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        AssistantService service = new AssistantService(
                builder.build(),
                "test-api-key",
                "test-model"
        );

        server.expect(requestTo("https://api.openai.com/v1/responses"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-api-key"))
                .andRespond(withSuccess(
                        "{\"output\":[{\"content\":[{\"type\":\"output_text\","
                                + "\"text\":\"Check the applications page.\"}]}]}",
                        MediaType.APPLICATION_JSON
                ));

        String reply = service.reply(new AssistantChatRequest("Where are applications?", List.of()));

        assertEquals("Check the applications page.", reply);
        server.verify();
    }

    @Test
    void rejectsRequestsWhenBackendKeyIsNotConfigured() {
        AssistantService service = new AssistantService(
                RestClient.builder().build(),
                "",
                "test-model"
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.reply(new AssistantChatRequest("Hello", List.of()))
        );

        assertEquals(503, exception.getStatusCode().value());
    }

    @Test
    void preservesAssistantSetupErrorInApiResponse() {
        String message = "The assistant is not configured. Set OPENAI_API_KEY on the backend.";
        ResponseStatusException exception = new ResponseStatusException(
                org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                message
        );
        MockHttpServletRequest request = new MockHttpServletRequest(
                "POST",
                "/api/assistant/chat"
        );

        ResponseEntity<ApiErrorResponse> response =
                new GlobalExceptionHandler().handleResponseStatus(exception, request);

        assertEquals(503, response.getStatusCode().value());
        assertEquals(message, response.getBody().message());
    }
}
