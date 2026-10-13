package com.example.seathold.dto;

import java.util.List;

public class CreateHoldRequestDto {
    private Long eventId;
    private List<Long> seatIds;
    private String customerId;

    public CreateHoldRequestDto() {
    }

    public CreateHoldRequestDto(Long eventId, List<Long> seatIds, String customerId) {
        this.eventId = eventId;
        this.seatIds = seatIds;
        this.customerId = customerId;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Long> seatIds) {
        this.seatIds = seatIds;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}
