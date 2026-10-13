package com.example.seathold.service;

import com.example.seathold.dto.CreateHoldRequestDto;
import com.example.seathold.dto.CreateHoldResponseDto;
import com.example.seathold.entity.Event;
import com.example.seathold.entity.Hold;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.HoldRepository;
import com.example.seathold.repository.SeatRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class HoldService {
    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;

    public HoldService(HoldRepository holdRepository, SeatRepository seatRepository, EventRepository eventRepository) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
    }

    @CacheEvict(value = "availableSeats", key = "#request.eventId")
    @Transactional
    public CreateHoldResponseDto createHold(CreateHoldRequestDto request) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(300);

        Event event = eventRepository.findById(request.getEventId()).orElseThrow();

        List<Seat> seats = seatRepository.findByIdInWithLock(request.getSeatIds());

        for (Seat seat : seats) {
            boolean isAvailable = seat.getStatus() == Seat.SeatStatus.AVAILABLE ||
                (seat.getStatus() == Seat.SeatStatus.HELD && seat.getHold() != null && seat.getHold().getExpiresAt().isBefore(now));

            if (!isAvailable) {
                throw new IllegalStateException("One or more seats are not available");
            }
        }

        Hold hold = new Hold();
        hold.setEvent(event);
        hold.setCustomerId(request.getCustomerId());
        hold.setCreatedAt(now);
        hold.setExpiresAt(expiresAt);

        hold = holdRepository.save(hold);

        for (Seat seat : seats) {
            seat.setStatus(Seat.SeatStatus.HELD);
            seat.setHold(hold);
        }
        seatRepository.saveAll(seats);

        return new CreateHoldResponseDto(
            hold.getId(),
            event.getId(),
            hold.getCustomerId(),
            request.getSeatIds(),
            hold.getExpiresAt()
        );
    }
}
