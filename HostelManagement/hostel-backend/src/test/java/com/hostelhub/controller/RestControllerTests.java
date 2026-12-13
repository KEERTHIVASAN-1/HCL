package com.hostelhub.controller;

import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Room;
import com.hostelhub.entity.Student;
import com.hostelhub.repository.AccountRepository;
import com.hostelhub.repository.AuthSessionRepository;
import com.hostelhub.security.ApiSecurityErrorHandler;
import com.hostelhub.security.BearerTokenAuthenticationFilter;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.service.HostelBlockService;
import com.hostelhub.service.RoomService;
import com.hostelhub.service.StudentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        HostelBlockController.class,
        RoomController.class,
        StudentController.class
})
@AutoConfigureMockMvc(addFilters = false)
class RestControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HostelBlockService hostelBlockService;

    @MockitoBean
    private RoomService roomService;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private AuthSessionRepository authSessionRepository;

    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private ApiSecurityErrorHandler apiSecurityErrorHandler;

    @MockitoBean
    private BearerTokenAuthenticationFilter bearerTokenAuthenticationFilter;

    @Test
    void hostelBlockEndpointsReturnExpectedDtosAndStatuses() throws Exception {
        HostelBlock block = hostelBlock(2L, "A", "Block A");
        when(hostelBlockService.getAll()).thenReturn(List.of(block));
        when(hostelBlockService.getById(2L)).thenReturn(block);
        when(hostelBlockService.create(any(HostelBlock.class))).thenReturn(block);
        when(hostelBlockService.update(eq(2L), any(HostelBlock.class))).thenReturn(block);

        mockMvc.perform(get("/api/hostel-blocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("A"));
        mockMvc.perform(get("/api/hostel-blocks/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
        mockMvc.perform(post("/api/hostel-blocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"A\",\"name\":\"Block A\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/hostel-blocks/2"))
                .andExpect(jsonPath("$.name").value("Block A"));
        mockMvc.perform(put("/api/hostel-blocks/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"A\",\"name\":\"Block A\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
        mockMvc.perform(delete("/api/hostel-blocks/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void roomEndpointsResolveBlockCodeAndReturnOccupancy() throws Exception {
        HostelBlock block = hostelBlock(3L, "A", "Block A");
        Room room = room(8L, block);
        when(hostelBlockService.getByCode("A")).thenReturn(block);
        when(roomService.getAll()).thenReturn(List.of(room));
        when(roomService.getById(8L)).thenReturn(room);
        when(roomService.getByHostelBlockId(3L)).thenReturn(List.of(room));
        when(roomService.create(any(Room.class), eq(3L))).thenReturn(room);
        when(roomService.update(eq(8L), any(Room.class), eq(3L))).thenReturn(room);
        when(roomService.getOccupancyCount(8L)).thenReturn(1L);

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].block").value("A"))
                .andExpect(jsonPath("$[0].occupied").value(1));
        mockMvc.perform(get("/api/rooms/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hostelBlockId").value(3));
        mockMvc.perform(get("/api/rooms/block/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("A-101"));
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"block\":\"A\",\"roomNumber\":\"A-101\","
                                + "\"floor\":1,\"roomType\":\"Double\",\"capacity\":2,"
                                + "\"monthlyFee\":1200}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomType").value("Double"));
        verify(roomService).create(any(Room.class), eq(3L));
        mockMvc.perform(put("/api/rooms/8")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hostelBlockId\":3,\"roomNumber\":\"A-101\","
                                + "\"floor\":1,\"roomType\":\"Double\",\"capacity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8));
        mockMvc.perform(delete("/api/rooms/8"))
                .andExpect(status().isNoContent());
    }

    @Test
    void studentEndpointsMapNameAndRoomIdAndReturnExpectedStatuses() throws Exception {
        Student assignedStudent = student(11L, "STU-001", "Alex Student", "alex@example.edu", 8L);
        Student unassignedStudent = student(11L, "STU-001", "Alex Student", "alex@example.edu", null);
        when(studentService.getAll()).thenReturn(List.of(assignedStudent));
        when(studentService.getById(11L)).thenReturn(assignedStudent);
        when(studentService.create(any(Student.class), eq(8L))).thenReturn(assignedStudent);
        when(studentService.update(eq(11L), any(Student.class), isNull()))
                .thenReturn(unassignedStudent);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alex Student"))
                .andExpect(jsonPath("$[0].roomId").value(8));
        mockMvc.perform(get("/api/students/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("STU-001"));
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"STU-001\",\"name\":\"Alex Student\","
                                + "\"email\":\"alex@example.edu\",\"roomId\":8}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").value(8));
        mockMvc.perform(put("/api/students/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"STU-001\",\"name\":\"Alex Student\","
                                + "\"email\":\"alex@example.edu\",\"roomId\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").doesNotExist());
        mockMvc.perform(delete("/api/students/11"))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidStudentRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex Student\",\"email\":\"alex@example.edu\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString(
                        "studentNumber"
                )));
        verify(studentService, never()).create(any(Student.class), any());
    }

    @Test
    void roomRequestWithoutBlockReferenceReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roomNumber\":\"A-101\",\"floor\":1,"
                                + "\"roomType\":\"Double\",\"capacity\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("hostelBlockId")
                ));
        verify(roomService, never()).create(any(Room.class), any());
    }

    @Test
    void capacityViolationReturnsConflict() throws Exception {
        when(studentService.create(any(Student.class), eq(8L)))
                .thenThrow(new BusinessRuleViolationException("Room with ID 8 is at capacity."));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"STU-001\",\"name\":\"Alex Student\","
                                + "\"email\":\"alex@example.edu\",\"roomId\":8}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Room with ID 8 is at capacity."));
    }

    @Test
    void serviceExceptionsBecomeNotFoundAndConflictResponses() throws Exception {
        when(hostelBlockService.getById(404L))
                .thenThrow(new ResourceNotFoundException("Hostel block with ID 404 was not found."));
        when(hostelBlockService.create(any(HostelBlock.class)))
                .thenThrow(new DuplicateResourceException("A hostel block with code 'A' already exists."));

        mockMvc.perform(get("/api/hostel-blocks/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(
                        "Hostel block with ID 404 was not found."
                ));
        mockMvc.perform(post("/api/hostel-blocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"A\",\"name\":\"Block A\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void unexpectedErrorDoesNotExposeInternalMessage() throws Exception {
        when(studentService.getById(99L)).thenThrow(new IllegalStateException("internal detail"));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.containsString("internal detail")
                        )
                ));
    }

    @Test
    void corsAllowsConfiguredFrontendAndRequiredMethods() throws Exception {
        mockMvc.perform(options("/api/rooms")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type,authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://localhost:5173"
                ))
                .andExpect(header().string(
                        "Access-Control-Allow-Methods",
                        org.hamcrest.Matchers.containsString("POST")
                ));
    }

    private HostelBlock hostelBlock(Long id, String code, String name) {
        HostelBlock hostelBlock = new HostelBlock();
        ReflectionTestUtils.setField(hostelBlock, "id", id);
        hostelBlock.setCode(code);
        hostelBlock.setName(name);
        return hostelBlock;
    }

    private Room room(Long id, HostelBlock hostelBlock) {
        Room room = new Room();
        ReflectionTestUtils.setField(room, "id", id);
        room.setRoomNumber("A-101");
        room.setFloor(1);
        room.setRoomType("Double");
        room.setCapacity(2);
        room.setHostelBlock(hostelBlock);
        return room;
    }

    private Student student(
            Long id,
            String studentNumber,
            String name,
            String email,
            Long roomId
    ) {
        Student student = new Student();
        ReflectionTestUtils.setField(student, "id", id);
        student.setStudentNumber(studentNumber);
        student.setFullName(name);
        student.setEmail(email);
        if (roomId != null) {
            Room room = new Room();
            ReflectionTestUtils.setField(room, "id", roomId);
            student.setRoom(room);
        }
        return student;
    }
}
