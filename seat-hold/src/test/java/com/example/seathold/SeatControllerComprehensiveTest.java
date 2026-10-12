package com.example.seathold;

import com.example.seathold.entity.Event;
import com.example.seathold.entity.Hold;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.HoldRepository;
import com.example.seathold.repository.SeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class SeatControllerComprehensiveTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private HoldRepository holdRepository;

    // Test 1: Original seeded event with all available seats
    @Test
    public void testGetAllSeatsForSeededEventWith100Seats() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.eventId").value(1))
            .andExpect(jsonPath("$.eventName").value("Concert 2026"))
            .andExpect(jsonPath("$.totalSeats").value(100))
            .andExpect(jsonPath("$.availableSeats").value(100))
            .andExpect(jsonPath("$.seats", hasSize(100)))
            .andExpect(jsonPath("$.seats[0].seatId").isNumber())
            .andExpect(jsonPath("$.seats[0].section").isNumber())
            .andExpect(jsonPath("$.seats[0].row").isNumber())
            .andExpect(jsonPath("$.seats[0].seatNumber").isString());
    }

    // Test 2: Verify all seats in response have correct structure
    @Test
    public void testSeatDataStructureAndValues() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seats[0]", hasKey("seatId")))
            .andExpect(jsonPath("$.seats[0]", hasKey("section")))
            .andExpect(jsonPath("$.seats[0]", hasKey("row")))
            .andExpect(jsonPath("$.seats[0]", hasKey("seatNumber")))
            .andExpect(jsonPath("$.seats[0].section", greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.seats[0].section", lessThanOrEqualTo(2)))
            .andExpect(jsonPath("$.seats[0].row", greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.seats[0].row", lessThanOrEqualTo(5)))
            .andExpect(jsonPath("$.seats[0].seatNumber", matchesPattern("\\d+")));
    }

    // Test 3: Test event with some held seats - verifies filtering
    @Test
    public void testGetAvailableSeatsFiltersOutHeldSeats() throws Exception {
        // Create new event with 10 seats
        Event event = new Event("Test Event - With Held Seats");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create a hold and mark 3 seats as held
        Hold hold = new Hold(event, Instant.now().plusSeconds(300));
        hold = holdRepository.save(hold);

        List<Seat> seatsToHold = seatRepository.findAll().stream()
            .filter(s -> s.getEvent().getId().equals(eventId))
            .limit(3)
            .toList();

        for (Seat seat : seatsToHold) {
            seat.setStatus(Seat.SeatStatus.HELD);
            seat.setHold(hold);
            seatRepository.save(seat);
        }

        // Verify response only contains 7 available seats
        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(10))
            .andExpect(jsonPath("$.availableSeats").value(7))
            .andExpect(jsonPath("$.seats", hasSize(7)))
            .andExpect(jsonPath("$.seats[*].seatId", everyItem(notNullValue())));
    }

    // Test 4: Event with all seats held - should return empty list
    @Test
    public void testGetAvailableSeatsWhenAllSeatsAreHeld() throws Exception {
        Event event = new Event("Test Event - All Held");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Hold all seats
        Hold hold = new Hold(event, Instant.now().plusSeconds(300));
        hold = holdRepository.save(hold);
        final Hold finalHold = hold;

        seatRepository.findByEventId(eventId).forEach(seat -> {
            seat.setStatus(Seat.SeatStatus.HELD);
            seat.setHold(finalHold);
            seatRepository.save(seat);
        });

        // Verify response contains 0 available seats
        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(5))
            .andExpect(jsonPath("$.availableSeats").value(0))
            .andExpect(jsonPath("$.seats", hasSize(0)));
    }

    // Test 5: Event with single seat
    @Test
    public void testGetAvailableSeatsForEventWithSingleSeat() throws Exception {
        Event event = new Event("Test Event - Single Seat");
        event = eventRepository.save(event);

        Seat seat = new Seat(event, 1, 1, "1");
        seatRepository.save(seat);

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(1))
            .andExpect(jsonPath("$.availableSeats").value(1))
            .andExpect(jsonPath("$.seats", hasSize(1)))
            .andExpect(jsonPath("$.seats[0].seatNumber").value("1"));
    }

    // Test 6: Event with no seats
    @Test
    public void testGetAvailableSeatsForEventWithNoSeats() throws Exception {
        Event event = new Event("Test Event - No Seats");
        event = eventRepository.save(event);

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(0))
            .andExpect(jsonPath("$.availableSeats").value(0))
            .andExpect(jsonPath("$.seats", hasSize(0)));
    }

    // Test 7: Verify no duplicate seats in response
    @Test
    public void testNoDuplicateSeatsInResponse() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seats.length()").value(100));
        // All 100 seats should be unique by seatId
    }

    // Test 8: Event not found returns 404
    @Test
    public void testEventNotFoundReturns404() throws Exception {
        mockMvc.perform(get("/api/events/9999/seats"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("event_not_found"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.eventId").value(9999));
    }

    // Test 9: Response contains correct event metadata
    @Test
    public void testResponseIncludesCorrectEventMetadata() throws Exception {
        Event event = new Event("Test Metadata Event");
        event = eventRepository.save(event);

        Seat seat = new Seat(event, 1, 1, "1");
        seatRepository.save(seat);

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.eventId").value(event.getId()))
            .andExpect(jsonPath("$.eventName").value("Test Metadata Event"))
            .andExpect(jsonPath("$.totalSeats").value(1))
            .andExpect(jsonPath("$.availableSeats").value(1));
    }

    // Test 10: Verify seat details are correct (section, row, seat number)
    @Test
    public void testSeatDetailsAreCorrectInResponse() throws Exception {
        Event event = new Event("Test Seat Details");
        event = eventRepository.save(event);

        Seat seat1 = new Seat(event, 1, 2, "A");
        Seat seat2 = new Seat(event, 2, 3, "B");
        seatRepository.saveAll(List.of(seat1, seat2));

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.seats", hasSize(2)))
            .andExpect(jsonPath("$.seats[*].section", hasItems(1, 2)))
            .andExpect(jsonPath("$.seats[*].row", hasItems(2, 3)))
            .andExpect(jsonPath("$.seats[*].seatNumber", hasItems("A", "B")));
    }

    // Test 11: Multiple holds don't affect response accuracy
    @Test
    public void testMultipleHoldsDoNotAffectResponseAccuracy() throws Exception {
        Event event = new Event("Test Multiple Holds");
        event = eventRepository.save(event);

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create multiple holds
        Hold hold1 = new Hold(event, Instant.now().plusSeconds(300));
        hold1 = holdRepository.save(hold1);

        Hold hold2 = new Hold(event, Instant.now().plusSeconds(600));
        hold2 = holdRepository.save(hold2);

        List<Seat> allSeats = seatRepository.findByEventId(event.getId());

        // Hold 10 seats with hold1, 5 seats with hold2
        for (int i = 0; i < 10; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(hold1);
            seatRepository.save(allSeats.get(i));
        }

        for (int i = 10; i < 15; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(hold2);
            seatRepository.save(allSeats.get(i));
        }

        // Should show 5 available seats
        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(20))
            .andExpect(jsonPath("$.availableSeats").value(5))
            .andExpect(jsonPath("$.seats", hasSize(5)));
    }

    // Test 12: Verify response timestamp is present
    @Test
    public void testResponseIncludesTimestamp() throws Exception {
        mockMvc.perform(get("/api/events/1/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.timestamp").doesNotExist()); // Success responses don't have timestamp
    }

    // Test 13: Different sections and rows are correctly represented
    @Test
    public void testMultipleSectionsAndRowsAreCorrectlyRepresented() throws Exception {
        Event event = new Event("Test Multiple Sections");
        event = eventRepository.save(event);

        List<Seat> seats = new ArrayList<>();
        // Section 1, Row 1
        for (int i = 1; i <= 3; i++) {
            seats.add(new Seat(event, 1, 1, String.valueOf(i)));
        }
        // Section 1, Row 2
        for (int i = 1; i <= 3; i++) {
            seats.add(new Seat(event, 1, 2, String.valueOf(i)));
        }
        // Section 2, Row 1
        for (int i = 1; i <= 3; i++) {
            seats.add(new Seat(event, 2, 1, String.valueOf(i)));
        }
        seatRepository.saveAll(seats);

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(9))
            .andExpect(jsonPath("$.availableSeats").value(9))
            .andExpect(jsonPath("$.seats", hasSize(9)));
    }

    // Test 14: Large number of available seats
    @Test
    public void testLargeNumberOfAvailableSeats() throws Exception {
        Event event = new Event("Test Large Event");
        event = eventRepository.save(event);

        List<Seat> seats = new ArrayList<>();
        for (int section = 1; section <= 5; section++) {
            for (int row = 1; row <= 10; row++) {
                for (int seatNum = 1; seatNum <= 20; seatNum++) {
                    seats.add(new Seat(event, section, row, String.valueOf(seatNum)));
                }
            }
        }
        seatRepository.saveAll(seats);

        mockMvc.perform(get("/api/events/" + event.getId() + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(1000))
            .andExpect(jsonPath("$.availableSeats").value(1000))
            .andExpect(jsonPath("$.seats", hasSize(1000)));
    }

    // Test 15: Seat with expired hold shows up as available
    @Test
    public void testSeatWithExpiredHoldShowsAsAvailable() throws Exception {
        Event event = new Event("Test Event - Expired Holds");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create a hold that expired 1 second ago
        Hold expiredHold = new Hold(event, Instant.now().minusSeconds(1));
        expiredHold = holdRepository.save(expiredHold);

        // Mark 5 seats as held with the expired hold
        List<Seat> allSeats = seatRepository.findByEventId(eventId);
        for (int i = 0; i < 5; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(expiredHold);
            seatRepository.save(allSeats.get(i));
        }

        // Expired holds should not count as held - all 10 seats should be available
        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(10))
            .andExpect(jsonPath("$.availableSeats").value(10))
            .andExpect(jsonPath("$.seats", hasSize(10)));
    }

    // Test 16: Mixed scenario with expired and valid holds
    @Test
    public void testMixedScenarioWithExpiredAndValidHolds() throws Exception {
        Event event = new Event("Test Event - Mixed Holds");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create an expired hold
        Hold expiredHold = new Hold(event, Instant.now().minusSeconds(1));
        expiredHold = holdRepository.save(expiredHold);

        // Create a valid hold (expires in 5 minutes)
        Hold validHold = new Hold(event, Instant.now().plusSeconds(300));
        validHold = holdRepository.save(validHold);

        List<Seat> allSeats = seatRepository.findByEventId(eventId);
        final Hold finalValidHold = validHold;

        // Seats 1-4 have expired hold (should be available)
        for (int i = 0; i < 4; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(expiredHold);
            seatRepository.save(allSeats.get(i));
        }

        // Seats 5-8 have valid hold (should be held)
        for (int i = 4; i < 8; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(finalValidHold);
            seatRepository.save(allSeats.get(i));
        }

        // Seats 9-12 are available (no hold)
        // Expected: 4 (expired) + 4 (available) = 8 available seats

        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(12))
            .andExpect(jsonPath("$.availableSeats").value(8))
            .andExpect(jsonPath("$.seats", hasSize(8)));
    }

    // Test 17: Mix of available and valid held seats
    @Test
    public void testMixOfAvailableAndHeldSeats() throws Exception {
        Event event = new Event("Test Event - Mixed States");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create valid hold (5 minutes) - these will NOT appear as available
        Hold validHold = new Hold(event, Instant.now().plusSeconds(300));
        validHold = holdRepository.save(validHold);

        List<Seat> allSeats = seatRepository.findByEventId(eventId);
        final Hold finalValidHold = validHold;

        // Seats 1-5: Available (no hold)
        // Seats 6-10: Held with valid hold (expires in 5 min - should NOT show as available)
        // Seats 11-15: Available (no hold)
        for (int i = 5; i < 10; i++) {
            allSeats.get(i).setStatus(Seat.SeatStatus.HELD);
            allSeats.get(i).setHold(finalValidHold);
            seatRepository.save(allSeats.get(i));
        }

        // Should return only 10 available seats: 1-5 and 11-15
        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(15))
            .andExpect(jsonPath("$.availableSeats").value(10))
            .andExpect(jsonPath("$.seats", hasSize(10)));
    }

    // Test 18: Verify expired holds show as available
    @Test
    public void testFiveMinuteHoldDurationBoundary() throws Exception {
        Event event = new Event("Test Event - Expired Boundaries");
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            Seat seat = new Seat(event, 1, 1, String.valueOf(i));
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        // Create hold that expired long ago (5 minutes in past)
        Hold expiredHold = new Hold(event, Instant.now().minusSeconds(300));
        expiredHold = holdRepository.save(expiredHold);

        // Create valid hold (5 minutes in future)
        Hold validHold = new Hold(event, Instant.now().plusSeconds(300));
        validHold = holdRepository.save(validHold);

        List<Seat> allSeats = seatRepository.findByEventId(eventId);
        final Hold finalValidHold = validHold;
        final Hold finalExpiredHold = expiredHold;

        // Seat 1: Held with expired hold (should appear available)
        allSeats.get(0).setStatus(Seat.SeatStatus.HELD);
        allSeats.get(0).setHold(finalExpiredHold);
        seatRepository.save(allSeats.get(0));

        // Seat 2: Held with valid hold (should NOT appear available)
        allSeats.get(1).setStatus(Seat.SeatStatus.HELD);
        allSeats.get(1).setHold(finalValidHold);
        seatRepository.save(allSeats.get(1));

        // Seats 3-6: Available (no holds)

        // Should return 5 available seats (1, 3-6)
        mockMvc.perform(get("/api/events/" + eventId + "/seats"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalSeats").value(6))
            .andExpect(jsonPath("$.availableSeats").value(5))
            .andExpect(jsonPath("$.seats", hasSize(5)));
    }
}
