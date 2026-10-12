package com.example.seathold;

import com.example.seathold.entity.Event;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class SeatHoldIntegrationTest {
    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Test
    public void testEventHas100SeatsAllAvailable() {
        List<Event> events = eventRepository.findAll();
        assertEquals(1, events.size(), "Should have exactly one event");

        Event event = events.get(0);
        List<Seat> seats = seatRepository.findAll();
        assertEquals(100, seats.size(), "Event should have 100 seats");

        for (Seat seat : seats) {
            assertEquals(Seat.SeatStatus.AVAILABLE, seat.getStatus(), "All seats should be AVAILABLE");
            assertEquals(event.getId(), seat.getEvent().getId(), "All seats should belong to the event");
        }
    }
}
