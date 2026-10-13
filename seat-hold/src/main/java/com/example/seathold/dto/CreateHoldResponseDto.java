package com.example.seathold.dto;

import java.time.Instant;
import java.util.List;

public class CreateHoldResponseDto {
    private String holdId;
    private Long eventId;
    private String customerId;
    private List<Long> seatIds;
    private Instant expiresAt;

    public CreateHoldResponseDto() {
    }

    public CreateHoldResponseDto(String holdId, Long eventId, String customerId, List<Long> seatIds, Instant expiresAt) {
        this.holdId = holdId;
        this.eventId = eventId;
        this.customerId = customerId;
        this.seatIds = seatIds;
        this.expiresAt = expiresAt;
    }

    public String getHoldId() {
        return holdId;
    }

    public void setHoldId(String holdId) {
        this.holdId = holdId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
