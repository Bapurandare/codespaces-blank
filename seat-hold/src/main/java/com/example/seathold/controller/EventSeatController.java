package com.example.seathold.controller;

import com.example.seathold.dto.SeatsResponseDto;
import com.example.seathold.service.SeatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventSeatController {
    private final SeatService seatService;

    public EventSeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @GetMapping("/{eventId}/seats")
    public ResponseEntity<SeatsResponseDto> getAvailableSeats(@PathVariable Long eventId) {
        SeatsResponseDto response = seatService.getAvailableSeats(eventId);
        return ResponseEntity.ok(response);
    }
}
