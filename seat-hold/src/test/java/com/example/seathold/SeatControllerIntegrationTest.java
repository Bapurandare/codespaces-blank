package com.example.seathold;

import com.example.seathold.dto.SeatsResponseDto;
import com.example.seathold.dto.ErrorResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SeatControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetAvailableSeatsSuccess() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.eventId").value(1))
            .andExpect(jsonPath("$.eventName").value("Concert 2026"))
            .andExpect(jsonPath("$.totalSeats").value(100))
            .andExpect(jsonPath("$.availableSeats").value(100))
            .andExpect(jsonPath("$.seats", hasSize(100)))
            .andExpect(jsonPath("$.seats[0].seatId").isNumber())
            .andExpect(jsonPath("$.seats[0].section").value(1))
            .andExpect(jsonPath("$.seats[0].row").value(1))
            .andExpect(jsonPath("$.seats[0].seatNumber").value("1"));
    }

    @Test
    public void testGetAvailableSeatsEventNotFound() throws Exception {
        mockMvc.perform(get("/api/events/999/seats"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("event_not_found"))
            .andExpect(jsonPath("$.message").value("Event with ID 999 does not exist"))
            .andExpect(jsonPath("$.eventId").value(999));
    }

    @Test
    public void testGetAvailableSeatsVerifySeatStructure() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seats[0]").exists())
            .andExpect(jsonPath("$.seats[0].seatId").exists())
            .andExpect(jsonPath("$.seats[0].section").exists())
            .andExpect(jsonPath("$.seats[0].row").exists())
            .andExpect(jsonPath("$.seats[0].seatNumber").exists());
    }

    @Test
    public void testGetAvailableSeatsVerifyAllSeatsPresent() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(100))
            .andExpect(jsonPath("$.availableSeats").value(100))
            .andExpect(jsonPath("$.seats.length()").value(100));
    }
}
