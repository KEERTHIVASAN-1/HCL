package com.hostelhub.controller;

import com.hostelhub.dto.CreateAccountRequest;
import com.hostelhub.entity.AccountRole;
import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Room;
import com.hostelhub.entity.Student;
import com.hostelhub.service.AuthService;
import com.hostelhub.service.HostelBlockService;
import com.hostelhub.service.RoomService;
import com.hostelhub.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hostelhub-domain-tests;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "hostelhub.bootstrap-admin.email=",
        "hostelhub.bootstrap-admin.password="
})
@AutoConfigureMockMvc
@Transactional
class DomainModulesIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private HostelBlockService hostelBlockService;

    @Autowired
    private RoomService roomService;

    @Test
    void feesEnforceOwnershipAndPreventOverpayment() throws Exception {
        Student student = createStudent("STU-FEE-1", "Fee Student", "fee.student@example.edu");
        Student otherStudent = createStudent(
                "STU-FEE-2",
                "Other Fee Student",
                "other.fee@example.edu"
        );
        createAccount("admin@example.edu", AccountRole.ADMIN, null);
        createAccount(student.getEmail(), AccountRole.STUDENT, student.getId());
        createAccount(otherStudent.getEmail(), AccountRole.STUDENT, otherStudent.getId());
        String adminToken = login("admin@example.edu");
        String studentToken = login(student.getEmail());
        String otherToken = login(otherStudent.getEmail());

        JsonNode fee = postJson(
                "/api/fees",
                "{\"studentId\":" + student.getId()
                        + ",\"title\":\"Term fee\",\"amount\":100.00,\"dueDate\":\"2030-06-30\"}",
                adminToken,
                201
        );
        long feeId = fee.get("id").asLong();

        mockMvc.perform(get("/api/fees").header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].balance").value(100.0));
        mockMvc.perform(get("/api/fees").header("Authorization", bearer(otherToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/fees/" + feeId)
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/fees/" + feeId + "/payments")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":101,\"method\":\"CASH\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/fees/" + feeId + "/payments")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":40,\"method\":\"BANK_TRANSFER\","
                                + "\"reference\":\"receipt-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PARTIALLY_PAID"))
                .andExpect(jsonPath("$.balance").value(60.0));
        mockMvc.perform(post("/api/fees/" + feeId + "/payments")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":60,\"method\":\"CASH\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.balance").value(0.0));

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].readAt").doesNotExist());
    }

    @Test
    void studentsSubmitApplicationsAndComplaintsAndStaffCanReviewThem() throws Exception {
        Student student = createStudent(
                "STU-REQ-1",
                "Request Student",
                "request.student@example.edu"
        );
        HostelBlock block = createBlock("REQ");
        createAccount("admin@example.edu", AccountRole.ADMIN, null);
        createAccount(student.getEmail(), AccountRole.STUDENT, student.getId());
        String adminToken = login("admin@example.edu");
        String studentToken = login(student.getEmail());

        mockMvc.perform(get("/api/students/me")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value(student.getStudentNumber()));
        mockMvc.perform(get("/api/students")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mockMvc.perform(get("/api/students/me/room")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isNoContent());

        JsonNode complaint = postJson(
                "/api/complaints",
                "{\"subject\":\"Leaking tap\",\"description\":\"The tap is leaking.\"}",
                studentToken,
                201
        );
        JsonNode application = postJson(
                "/api/applications",
                "{\"preferredBlockId\":" + block.getId()
                        + ",\"reason\":\"I need accommodation for the semester.\"}",
                studentToken,
                201
        );

        mockMvc.perform(get("/api/complaints")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/applications")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
        mockMvc.perform(patch("/api/complaints/" + complaint.get("id").asLong() + "/status")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mockMvc.perform(patch("/api/applications/" + application.get("id").asLong() + "/review")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"reviewNote\":\"Approved.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mockMvc.perform(get("/api/applications/" + application.get("id").asLong())
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewNote").value("Approved."));
        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", bearer(studentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void dashboardCountsComeFromPersistedRecords() throws Exception {
        Student student = createStudent("STU-DASH-1", "Dashboard Student", "dash@example.edu");
        HostelBlock block = createBlock("DASH");
        Room room = new Room();
        room.setRoomNumber("D-101");
        room.setFloor(1);
        room.setRoomType("Single");
        room.setCapacity(2);
        roomService.create(room, block.getId());
        studentService.assignRoom(student.getId(), room.getId());

        createAccount("admin@example.edu", AccountRole.ADMIN, null);
        String adminToken = login("admin@example.edu");
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hostelBlocks").value(1))
                .andExpect(jsonPath("$.rooms").value(1))
                .andExpect(jsonPath("$.students").value(1))
                .andExpect(jsonPath("$.occupiedBeds").value(1))
                .andExpect(jsonPath("$.totalCapacity").value(2))
                .andExpect(jsonPath("$.availableBeds").value(1));
        mockMvc.perform(get("/api/dashboard/occupancy-by-block")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].block").value("Dashboard block"))
                .andExpect(jsonPath("$[0].occupied").value(1))
                .andExpect(jsonPath("$[0].capacity").value(2));
    }

    @Test
    void studentCanReadOnlyTheirOwnRoomRoster() throws Exception {
        HostelBlock block = createBlock("ROOMS");
        Room firstRoom = createRoom(block, "R-101");
        Room secondRoom = createRoom(block, "R-102");
        Student firstStudent = createStudent(
                "STU-ROOM-1",
                "First Room Student",
                "first.room@example.edu",
                firstRoom.getId()
        );
        createStudent(
                "STU-ROOM-2",
                "Second Room Student",
                "second.room@example.edu",
                secondRoom.getId()
        );
        createAccount(firstStudent.getEmail(), AccountRole.STUDENT, firstStudent.getId());
        String token = login(firstStudent.getEmail());

        mockMvc.perform(get("/api/rooms/" + firstRoom.getId() + "/students")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentNumber").value(firstStudent.getStudentNumber()));
        mockMvc.perform(get("/api/rooms/" + secondRoom.getId() + "/students")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/rooms/available")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }

    private Student createStudent(String number, String name, String email) {
        return createStudent(number, name, email, null);
    }

    private Student createStudent(String number, String name, String email, Long roomId) {
        Student student = new Student();
        student.setStudentNumber(number);
        student.setFullName(name);
        student.setEmail(email);
        return studentService.create(student, roomId);
    }

    private HostelBlock createBlock(String code) {
        HostelBlock block = new HostelBlock();
        block.setCode(code);
        block.setName("Dashboard block");
        return hostelBlockService.create(block);
    }

    private Room createRoom(HostelBlock block, String roomNumber) {
        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setFloor(1);
        room.setRoomType("Single");
        room.setCapacity(1);
        return roomService.create(room, block.getId());
    }

    private void createAccount(String email, AccountRole role, Long studentId) {
        authService.createAccount(new CreateAccountRequest(
                email,
                role == AccountRole.STUDENT ? "Student User" : "Hostel User",
                "correct horse battery",
                role,
                studentId
        ));
    }

    private String login(String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email
                                + "\",\"password\":\"correct horse battery\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("token").asString();
    }

    private JsonNode postJson(String path, String json, String token, int expectedStatus)
            throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(expectedStatus))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
