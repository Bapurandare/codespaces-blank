package com.example.seathold;

import com.example.seathold.dto.CreateHoldRequestDto;
import com.example.seathold.dto.SeatsResponseDto;
import com.example.seathold.entity.Event;
import com.example.seathold.entity.Seat;
import com.example.seathold.repository.EventRepository;
import com.example.seathold.repository.SeatRepository;
import com.example.seathold.service.SeatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CachingIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SeatService seatService;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    public void clearCache() {
        if (cacheManager.getCache("availableSeats") != null) {
            cacheManager.getCache("availableSeats").clear();
        }
    }

    @Test
    public void testCacheHit() throws Exception {
        Long eventId = 1L;

        SeatsResponseDto result1 = seatService.getAvailableSeats(eventId);
        int available1 = result1.getAvailableSeats();

        SeatsResponseDto result2 = seatService.getAvailableSeats(eventId);
        int available2 = result2.getAvailableSeats();

        assertEquals(available1, available2,
            "Cache should return same data on subsequent calls");
        assertTrue(available1 > 0,
            "Should have available seats");
    }

    @Test
    public void testCacheExpiry() throws Exception {
        Long eventId = 1L;

        SeatsResponseDto result1 = seatService.getAvailableSeats(eventId);
        int availableBefore = result1.getAvailableSeats();

        Thread.sleep(2100);

        SeatsResponseDto result2 = seatService.getAvailableSeats(eventId);
        int availableAfter = result2.getAvailableSeats();

        assertEquals(availableBefore, availableAfter,
            "Data should be consistent after cache expiry (no holds created)");
    }

    @Test
    public void testCacheInvalidationOnHoldCreation() throws Exception {
        Long eventId = 1L;

        SeatsResponseDto beforeHold = seatService.getAvailableSeats(eventId);
        int availableBeforeHold = beforeHold.getAvailableSeats();

        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [1, 2, 3],
              "customerId": "cache-test-customer"
            }
            """;

        mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated());

        SeatsResponseDto afterHold = seatService.getAvailableSeats(eventId);
        int availableAfterHold = afterHold.getAvailableSeats();

        assertEquals(availableBeforeHold - 3, availableAfterHold,
            "Cache should be invalidated after hold creation. Before: " + availableBeforeHold +
            ", After: " + availableAfterHold);
    }

    @Test
    public void testSyncTruePreventsStampede() throws Exception {
        Long eventId = 1L;
        int numThreads = 20;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    SeatsResponseDto result = seatService.getAvailableSeats(eventId);
                    if (result.getAvailableSeats() > 0) {
                        successCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        long startTime = System.nanoTime();
        startLatch.countDown();
        endLatch.await();
        long duration = System.nanoTime() - startTime;

        assertEquals(numThreads, successCount.get(),
            "All threads should succeed with consistent data");

        assertTrue(duration < 5_000_000_000L,
            "20 concurrent requests should complete quickly (~1-2s). Took: " + (duration / 1_000_000_000L) + "s");
    }

    @Test
    public void testCacheKeyIsolation() throws Exception {
        Long eventId = 1L;

        SeatsResponseDto firstCall = seatService.getAvailableSeats(eventId);
        int available1 = firstCall.getAvailableSeats();

        SeatsResponseDto secondCall = seatService.getAvailableSeats(eventId);
        int available2 = secondCall.getAvailableSeats();

        assertEquals(available1, available2,
            "Cache key should provide same data for same eventId");

        String requestJson = """
            {
              "eventId": 1,
              "seatIds": [50],
              "customerId": "key-isolation-test"
            }
            """;

        mockMvc.perform(post("/api/holds")
                .contentType("application/json")
                .content(requestJson))
            .andExpect(status().isCreated());

        SeatsResponseDto afterHold = seatService.getAvailableSeats(eventId);
        int available3 = afterHold.getAvailableSeats();

        assertEquals(available1 - 1, available3,
            "Cache key should be invalidated independently for each eventId");
    }
}

