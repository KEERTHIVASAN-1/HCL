package com.example.assignment8.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:assignment8;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class RoomAllocationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRoomAndAllocateThroughTheApi() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roomNumber\":\"A-101\",\"capacity\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNumber").value("A-101"))
                .andExpect(jsonPath("$.available").value(4))
                .andReturn();

        JsonNode createdRoom = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long roomId = createdRoom.get("id").asLong();

        mockMvc.perform(post("/api/rooms/" + roomId + "/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"beds\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.occupied").value(2))
                .andExpect(jsonPath("$.available").value(2));
    }
}
