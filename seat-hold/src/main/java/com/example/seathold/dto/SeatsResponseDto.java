package com.example.seathold.dto;

import java.util.List;

public class SeatsResponseDto {
    private Long eventId;
    private String eventName;
    private Integer totalSeats;
    private Integer availableSeats;
    private List<SeatDto> seats;

    public SeatsResponseDto() {}

    public SeatsResponseDto(Long eventId, String eventName, Integer totalSeats, Integer availableSeats, List<SeatDto> seats) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.seats = seats;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public List<SeatDto> getSeats() {
        return seats;
    }

    public void setSeats(List<SeatDto> seats) {
        this.seats = seats;
    }
}
