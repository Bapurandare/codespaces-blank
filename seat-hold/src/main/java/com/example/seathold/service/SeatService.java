package com.example.seathold.service;

import com.example.seathold.dto.SeatDto;
import com.example.seathold.dto.SeatsResponseDto;
import com.example.seathold.entity.Event;
import com.example.seathold.entity.Seat;
import com.example.seathold.exception.EventNotFoundException;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.SeatRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeatService {
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public SeatService(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @Cacheable(value = "availableSeats", key = "#eventId", sync = true)
    public SeatsResponseDto getAvailableSeats(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new EventNotFoundException(
                "Event with ID " + eventId + " does not exist",
                eventId
            ));

        List<Seat> allSeats = seatRepository.findByEventId(eventId);
        Instant now = Instant.now();
        List<Seat> availableSeats = seatRepository.findAvailableAndExpiredSeats(eventId, now);

        List<SeatDto> seatDtos = availableSeats.stream()
            .map(seat -> new SeatDto(seat.getId(), seat.getSection(), seat.getRow(), seat.getSeatNumber()))
            .collect(Collectors.toList());

        return new SeatsResponseDto(
            event.getId(),
            event.getName(),
            allSeats.size(),
            availableSeats.size(),
            seatDtos
        );
    }
}
