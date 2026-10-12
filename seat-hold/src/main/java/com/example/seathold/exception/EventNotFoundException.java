package com.example.seathold.exception;

public class EventNotFoundException extends RuntimeException {
    private Long eventId;

    public EventNotFoundException(String message) {
        super(message);
    }

    public EventNotFoundException(String message, Long eventId) {
        super(message);
        this.eventId = eventId;
    }

    public Long getEventId() {
        return eventId;
    }
}
