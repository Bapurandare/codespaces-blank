package com.example.seathold.config;

public class ErrorMessages {
    // Validation errors
    public static final String EVENT_ID_NOT_POSITIVE =
        "Event ID must be a positive integer";
    public static final String SEAT_IDS_REQUIRED =
        "At least one seat must be selected";
    public static final String CUSTOMER_ID_NOT_BLANK =
        "Customer ID cannot be blank";
    public static final String SEAT_NUMBER_NOT_BLANK =
        "Seat number cannot be blank";
    public static final String SECTION_NOT_POSITIVE =
        "Section must be a positive integer";
    public static final String ROW_NOT_POSITIVE =
        "Row must be a positive integer";

    // Business logic errors
    public static final String EVENT_NOT_FOUND =
        "Event with ID %d does not exist";
    public static final String SEATS_UNAVAILABLE =
        "One or more requested seats are not available";
    public static final String HOLD_NOT_FOUND =
        "Hold with ID %s does not exist";
}
