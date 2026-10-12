package com.example.seathold.config;

import com.example.seathold.entity.Event;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.SeatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public DataLoader(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        Event event = new Event("Concert 2026");
        event = eventRepository.save(event);

        int sections = 2;
        int rows = 5;
        int seatsPerRow = 10;

        for (int s = 1; s <= sections; s++) {
            for (int r = 1; r <= rows; r++) {
                for (int seat = 1; seat <= seatsPerRow; seat++) {
                    String seatNumber = String.valueOf(seat);
                    Seat newSeat = new Seat(event, s, r, seatNumber);
                    seatRepository.save(newSeat);
                }
            }
        }
    }
}
