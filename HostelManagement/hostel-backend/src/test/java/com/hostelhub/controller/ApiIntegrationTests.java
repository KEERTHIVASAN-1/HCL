package com.hostelhub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hostelhub-stage3;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class ApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void sonarDemoFailsForWrongExpectedStatus() throws Exception {
        mockMvc.perform(get("/api/hostel-blocks"))
                .andExpect(status().isConflict());
    }

    @Test
    void crudEndpointsEnforceUniquenessAndRoomCapacity() throws Exception {
        mockMvc.perform(get("/api/hostel-blocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        JsonNode block = postJson(
                "/api/hostel-blocks",
                "{\"code\":\"A\",\"name\":\"Block A\"}",
                201
        );
        long blockId = block.get("id").asLong();

        mockMvc.perform(get("/api/hostel-blocks/" + blockId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("A"));
        mockMvc.perform(put("/api/hostel-blocks/" + blockId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"A\",\"name\":\"Updated Block A\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Block A"));
        postJson("/api/hostel-blocks", "{\"code\":\"A\",\"name\":\"Duplicate\"}", 409);
        postJson(
                "/api/rooms",
                "{\"block\":\"MISSING\",\"roomNumber\":\"X-101\",\"floor\":1,"
                        + "\"roomType\":\"Single\",\"capacity\":1}",
                404
        );

        JsonNode room = postJson(
                "/api/rooms",
                "{\"block\":\"A\",\"roomNumber\":\"A-101\",\"floor\":1,"
                        + "\"roomType\":\"Double\",\"capacity\":2,\"monthlyFee\":1200}",
                201
        );
        long roomId = room.get("id").asLong();

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].block").value("A"))
                .andExpect(jsonPath("$[0].occupied").value(0));
        mockMvc.perform(get("/api/rooms/" + roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hostelBlockId").value(blockId));
        mockMvc.perform(get("/api/rooms/block/" + blockId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("A-101"));
        mockMvc.perform(put("/api/rooms/" + roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hostelBlockId\":" + blockId
                                + ",\"roomNumber\":\"A-101\",\"floor\":1,"
                                + "\"roomType\":\"Double\",\"capacity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(2));
        postJson(
                "/api/rooms",
                "{\"block\":\"A\",\"roomNumber\":\"A-101\",\"floor\":1,"
                        + "\"roomType\":\"Double\",\"capacity\":2}",
                409
        );
        JsonNode secondRoom = postJson(
                "/api/rooms",
                "{\"block\":\"A\",\"roomNumber\":\"A-102\",\"floor\":1,"
                        + "\"roomType\":\"Single\",\"capacity\":1}",
                201
        );
        long secondRoomId = secondRoom.get("id").asLong();

        JsonNode firstStudent = postJson(
                "/api/students",
                studentBody("STU-001", "Alex Student", "alex@example.edu", null),
                201
        );
        long firstStudentId = firstStudent.get("id").asLong();
        mockMvc.perform(put("/api/students/" + firstStudentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(
                                "STU-001",
                                "Alex Student",
                                "alex@example.edu",
                                roomId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(roomId));
        JsonNode secondStudent = postJson(
                "/api/students",
                studentBody("STU-002", "Sam Student", "sam@example.edu", roomId),
                201
        );
        long secondStudentId = secondStudent.get("id").asLong();
        postJson(
                "/api/students",
                studentBody("STU-005", "Invalid Room Student", "invalid@example.edu", 999999L),
                404
        );

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/students/" + firstStudentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex Student"))
                .andExpect(jsonPath("$.roomId").value(roomId));

        postJson(
                "/api/students",
                studentBody("STU-001", "Another Student", "another@example.edu", null),
                409
        );
        postJson(
                "/api/students",
                studentBody("STU-003", "Another Student", "alex@example.edu", null),
                409
        );
        postJson(
                "/api/students",
                studentBody("STU-004", "Full Room Student", "full@example.edu", roomId),
                409
        );

        mockMvc.perform(put("/api/students/" + firstStudentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(
                                "STU-001",
                                "Alex Updated",
                                "alex@example.edu",
                                roomId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex Updated"))
                .andExpect(jsonPath("$.roomId").value(roomId));

        mockMvc.perform(put("/api/rooms/" + roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"block\":\"A\",\"roomNumber\":\"A-101\","
                                + "\"floor\":1,\"roomType\":\"Double\",\"capacity\":1}"))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/students/" + firstStudentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(
                                "STU-001",
                                "Alex Updated",
                                "alex@example.edu",
                                secondRoomId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(secondRoomId));
        mockMvc.perform(put("/api/students/" + secondStudentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(
                                "STU-002",
                                "Sam Student",
                                "sam@example.edu",
                                secondRoomId
                        )))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/rooms/" + roomId))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/hostel-blocks/" + blockId))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/students/" + firstStudentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentBody(
                                "STU-001",
                                "Alex Updated",
                                "alex@example.edu",
                                null
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").doesNotExist());
        mockMvc.perform(delete("/api/students/" + secondStudentId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/students/" + firstStudentId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/rooms/" + roomId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/rooms/" + secondRoomId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/hostel-blocks/" + blockId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/999999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/students/not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void roomAssignmentSupportsReassignmentTransferAndVacating() throws Exception {
        createBlock("A");
        long firstRoomId = createRoom("A", "A-101", 2);
        long secondRoomId = createRoom("A", "A-102", 2);
        long studentId = createStudent(
                "STU-101",
                "Room Assignment Student",
                "assignment@example.edu",
                null
        );

        mockMvc.perform(put("/api/students/" + studentId + "/room/" + firstRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(firstRoomId));
        mockMvc.perform(put("/api/students/" + studentId + "/room/" + firstRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(firstRoomId));
        mockMvc.perform(get("/api/rooms/" + firstRoomId + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(studentId));

        mockMvc.perform(put("/api/students/" + studentId + "/room/" + secondRoomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(secondRoomId));
        mockMvc.perform(get("/api/rooms/" + firstRoomId + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/rooms/" + secondRoomId + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentNumber").value("STU-101"));

        mockMvc.perform(delete("/api/students/" + studentId + "/room"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").doesNotExist());
        mockMvc.perform(delete("/api/students/" + studentId + "/room"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/rooms/" + secondRoomId + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void roomAssignmentRejectsFullRoomsAndInvalidReferences() throws Exception {
        createBlock("B");
        long roomId = createRoom("B", "B-101", 1);
        long assignedStudentId = createStudent(
                "STU-201",
                "Assigned Student",
                "assigned@example.edu",
                roomId
        );
        long unassignedStudentId = createStudent(
                "STU-202",
                "Unassigned Student",
                "unassigned@example.edu",
                null
        );

        mockMvc.perform(put("/api/students/" + unassignedStudentId + "/room/" + roomId))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/students/" + assignedStudentId + "/room/999999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/students/999999/room/" + roomId))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/rooms/999999/students"))
                .andExpect(status().isNotFound());
    }

    @Test
    void failedTransferToFullRoomKeepsOriginalAssignment() throws Exception {
        createBlock("C");
        long originalRoomId = createRoom("C", "C-101", 2);
        long fullRoomId = createRoom("C", "C-102", 1);
        long studentId = createStudent(
                "STU-301",
                "Transfer Student",
                "transfer@example.edu",
                originalRoomId
        );
        createStudent(
                "STU-302",
                "Destination Occupant",
                "occupant@example.edu",
                fullRoomId
        );

        mockMvc.perform(put("/api/students/" + studentId + "/room/" + fullRoomId))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/students/" + studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(originalRoomId));
        mockMvc.perform(get("/api/rooms/" + originalRoomId + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void availableRoomsReturnOccupancyAndAvailableSeats() throws Exception {
        createBlock("D");
        long fullRoomId = createRoom("D", "D-101", 1);
        long availableRoomId = createRoom("D", "D-102", 2);
        createStudent("STU-401", "Full Room Student", "full@example.edu", fullRoomId);

        mockMvc.perform(get("/api/rooms/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(availableRoomId))
                .andExpect(jsonPath("$[0].roomNumber").value("D-102"))
                .andExpect(jsonPath("$[0].block").value("D"))
                .andExpect(jsonPath("$[0].hostelBlockId").isNotEmpty())
                .andExpect(jsonPath("$[0].floor").value(1))
                .andExpect(jsonPath("$[0].roomType").value("Single"))
                .andExpect(jsonPath("$[0].capacity").value(2))
                .andExpect(jsonPath("$[0].occupied").value(0))
                .andExpect(jsonPath("$[0].availableSeats").value(2));

        createStudent("STU-402", "Available Room Student One", "one@example.edu", availableRoomId);
        createStudent("STU-403", "Available Room Student Two", "two@example.edu", availableRoomId);
        mockMvc.perform(get("/api/rooms/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private JsonNode postJson(String path, String body, int expectedStatus) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn();
        if (expectedStatus != 201) {
            return objectMapper.createObjectNode();
        }
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private void createBlock(String code) throws Exception {
        postJson(
                "/api/hostel-blocks",
                "{\"code\":\"" + code + "\",\"name\":\"Block " + code + "\"}",
                201
        );
    }

    private long createRoom(String blockCode, String roomNumber, int capacity) throws Exception {
        JsonNode room = postJson(
                "/api/rooms",
                "{\"block\":\"" + blockCode + "\",\"roomNumber\":\"" + roomNumber
                        + "\",\"floor\":1,\"roomType\":\"Single\",\"capacity\":"
                        + capacity + "}",
                201
        );
        return room.get("id").asLong();
    }

    private long createStudent(
            String studentNumber,
            String name,
            String email,
            Long roomId
    ) throws Exception {
        JsonNode student = postJson(
                "/api/students",
                studentBody(studentNumber, name, email, roomId),
                201
        );
        return student.get("id").asLong();
    }

    private String studentBody(String studentNumber, String name, String email, Long roomId)
            throws Exception {
        return objectMapper.writeValueAsString(new StudentBody(
                studentNumber,
                name,
                email,
                roomId
        ));
    }

    private record StudentBody(String studentNumber, String name, String email, Long roomId) {
    }
}
