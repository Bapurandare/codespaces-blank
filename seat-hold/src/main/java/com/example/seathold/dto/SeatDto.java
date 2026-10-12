package com.example.seathold.dto;

public class SeatDto {
    private Long seatId;
    private Integer section;
    private Integer row;
    private String seatNumber;

    public SeatDto() {}

    public SeatDto(Long seatId, Integer section, Integer row, String seatNumber) {
        this.seatId = seatId;
        this.section = section;
        this.row = row;
        this.seatNumber = seatNumber;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public Integer getSection() {
        return section;
    }

    public void setSection(Integer section) {
        this.section = section;
    }

    public Integer getRow() {
        return row;
    }

    public void setRow(Integer row) {
        this.row = row;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
}
