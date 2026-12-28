package com.example.assignment8.controller;

import com.example.assignment8.entity.Room;
import com.example.assignment8.service.RoomAllocationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoomAllocationController.class)
class RoomAllocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomAllocationService roomAllocationService;

    @Test
    void allocateReturnsTheUpdatedRoom() throws Exception {
        Room room = new Room("A-101", 4);
        room.setOccupied(2);
        when(roomAllocationService.allocate(eq(7L), eq(2))).thenReturn(room);

        mockMvc.perform(post("/api/rooms/7/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"beds\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomNumber").value("A-101"))
                .andExpect(jsonPath("$.occupied").value(2))
                .andExpect(jsonPath("$.available").value(2));

        verify(roomAllocationService).allocate(7L, 2);
    }

    @Test
    void invalidAllocationReturnsBadRequestWithoutCallingTheService() throws Exception {
        mockMvc.perform(post("/api/rooms/7/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"beds\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(roomAllocationService, never()).allocate(eq(7L), anyInt());
    }
}
