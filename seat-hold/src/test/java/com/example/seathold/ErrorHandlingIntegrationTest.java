package com.example.seathold;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ErrorHandlingIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testErrorResponseIncludesTimestamp() throws Exception {
        mockMvc.perform(get("/api/events/999/seats"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("event_not_found"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.eventId").value(999))
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    public void testSuccessResponseDoesNotIncludeFieldErrors() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.eventId").value(1))
            .andExpect(jsonPath("$.eventName").value("Concert 2026"))
            .andExpect(jsonPath("$.seats").isArray())
            .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    public void testErrorResponseStructureForNotFound() throws Exception {
        mockMvc.perform(get("/api/events/999/seats"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$").hasJsonPath())
            .andExpect(jsonPath("$.error").isString())
            .andExpect(jsonPath("$.message").isString())
            .andExpect(jsonPath("$.timestamp").exists());
    }
}

