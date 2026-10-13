package com.example.seathold;

import com.example.seathold.entity.Hold;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.HoldRepository;
import com.example.seathold.repository.SeatRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CreateHoldIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HoldRepository holdRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testCreateHoldWithFiveSeats() throws Exception {
        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [61, 62, 63, 64, 65],
              "customerId": "customer-123"
            }
            """;

        mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.holdId").exists())
            .andExpect(jsonPath("$.eventId").value(1))
            .andExpect(jsonPath("$.customerId").value("customer-123"))
            .andExpect(jsonPath("$.seatIds", hasItems(61, 62, 63, 64, 65)))
            .andExpect(jsonPath("$.expiresAt").exists());
    }

    @Test
    public void testCreateHoldPersistesToDatabase() throws Exception {
        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [66, 67, 68],
              "customerId": "customer-456"
            }
            """;

        String response = mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String holdId = objectMapper.readTree(response).get("holdId").asText();
        Hold hold = holdRepository.findById(holdId).orElseThrow();

        assert hold.getEvent().getId().equals(1L);
        assert hold.getCustomerId().equals("customer-456");
    }

    @Test
    public void testSeatsMarkedAsHeld() throws Exception {
        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [71, 72, 73],
              "customerId": "customer-789"
            }
            """;

        String response = mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String holdId = objectMapper.readTree(response).get("holdId").asText();

        List<Seat> seats = seatRepository.findByIdIn(Arrays.asList(71L, 72L, 73L));
        for (Seat seat : seats) {
            assert seat.getStatus().toString().equals("HELD");
            assert seat.getHold().getId().equals(holdId);
        }
    }

    @Test
    public void testExpiresAtIsSet() throws Exception {
        Instant beforeCreation = Instant.now();

        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [81, 82],
              "customerId": "customer-999"
            }
            """;

        String response = mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

        Instant afterCreation = Instant.now();
        Instant expiresAt = Instant.parse(objectMapper.readTree(response).get("expiresAt").asText());

        assert expiresAt.isAfter(beforeCreation.plusSeconds(300).minusSeconds(1));
        assert expiresAt.isBefore(afterCreation.plusSeconds(300).plusSeconds(1));
    }

    @Test
    public void testConcurrentBookingSameSeatOnlyOneSucceeds() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        Thread thread1 = new Thread(() -> {
            try {
                startLatch.await();
                String requestJson = """
                    {
                      "eventId": 1,
                      "seatIds": [91],
                      "customerId": "customer-t1"
                    }
                    """;

                int status = mockMvc.perform(post("/api/holds")
                        .contentType("application/json")
                        .content(requestJson))
                    .andReturn()
                    .getResponse()
                    .getStatus();

                if (status == 201) {
                    successCount.incrementAndGet();
                } else if (status == 409) {
                    conflictCount.incrementAndGet();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        Thread thread2 = new Thread(() -> {
            try {
                startLatch.await();
                String requestJson = """
                    {
                      "eventId": 1,
                      "seatIds": [91],
                      "customerId": "customer-t2"
                    }
                    """;

                int status = mockMvc.perform(post("/api/holds")
                        .contentType("application/json")
                        .content(requestJson))
                    .andReturn()
                    .getResponse()
                    .getStatus();

                if (status == 201) {
                    successCount.incrementAndGet();
                } else if (status == 409) {
                    conflictCount.incrementAndGet();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        thread1.start();
        thread2.start();
        startLatch.countDown();

        thread1.join();
        thread2.join();

        assert successCount.get() == 1 : "Exactly one request should succeed";
        assert conflictCount.get() == 1 : "Exactly one request should get 409 conflict";
    }

    @Test
    public void testPartialBookingRollback() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        // Thread 1: tries to book seats 95, 96, 97
        Thread thread1 = new Thread(() -> {
            try {
                startLatch.await();
                String requestJson = """
                    {
                      "eventId": 1,
                      "seatIds": [95, 96, 97],
                      "customerId": "customer-thread1"
                    }
                    """;

                int status = mockMvc.perform(post("/api/holds")
                        .contentType("application/json")
                        .content(requestJson))
                    .andReturn()
                    .getResponse()
                    .getStatus();

                if (status == 201) {
                    successCount.incrementAndGet();
                } else if (status == 409) {
                    conflictCount.incrementAndGet();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        // Thread 2: tries to book seat 96 (conflicts with thread1)
        Thread thread2 = new Thread(() -> {
            try {
                startLatch.await();
                String requestJson = """
                    {
                      "eventId": 1,
                      "seatIds": [96],
                      "customerId": "customer-thread2"
                    }
                    """;

                int status = mockMvc.perform(post("/api/holds")
                        .contentType("application/json")
                        .content(requestJson))
                    .andReturn()
                    .getResponse()
                    .getStatus();

                if (status == 201) {
                    successCount.incrementAndGet();
                } else if (status == 409) {
                    conflictCount.incrementAndGet();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        thread1.start();
        thread2.start();
        startLatch.countDown();

        thread1.join();
        thread2.join();

        assert successCount.get() == 1 : "Exactly one request should succeed";
        assert conflictCount.get() == 1 : "Exactly one request should get 409 conflict";

        // Verify rollback: the failed request should NOT have partially held seats
        List<Seat> seats = seatRepository.findByIdIn(Arrays.asList(95L, 96L, 97L));
        int heldCount = 0;
        for (Seat seat : seats) {
            if (seat.getStatus() == Seat.SeatStatus.HELD) {
                heldCount++;
            }
        }

        // Either all 3 seats are held (thread1 won) or only 1 is held (thread2 won)
        // But never 2 held (which would be partial booking)
        assert heldCount == 3 || heldCount == 1 :
            "Should have either all 3 seats held or just 1 seat held, not partial booking. Got: " + heldCount;
    }
}
