package com.hotel.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class PricingResponse {

    private Long roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int numberOfNights;
    private BigDecimal basePricePerNight;
    private BigDecimal averageMultiplier;
    private BigDecimal totalAmount;
    private Map<String, BigDecimal> dailyBreakdown;

    public PricingResponse() {}

    public PricingResponse(Long roomId, LocalDate checkIn, LocalDate checkOut, int numberOfNights,
                           BigDecimal basePricePerNight, BigDecimal averageMultiplier,
                           BigDecimal totalAmount, Map<String, BigDecimal> dailyBreakdown) {
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfNights = numberOfNights;
        this.basePricePerNight = basePricePerNight;
        this.averageMultiplier = averageMultiplier;
        this.totalAmount = totalAmount;
        this.dailyBreakdown = dailyBreakdown;
    }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

    public int getNumberOfNights() { return numberOfNights; }
    public void setNumberOfNights(int numberOfNights) { this.numberOfNights = numberOfNights; }

    public BigDecimal getBasePricePerNight() { return basePricePerNight; }
    public void setBasePricePerNight(BigDecimal basePricePerNight) { this.basePricePerNight = basePricePerNight; }

    public BigDecimal getAverageMultiplier() { return averageMultiplier; }
    public void setAverageMultiplier(BigDecimal averageMultiplier) { this.averageMultiplier = averageMultiplier; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public Map<String, BigDecimal> getDailyBreakdown() { return dailyBreakdown; }
    public void setDailyBreakdown(Map<String, BigDecimal> dailyBreakdown) { this.dailyBreakdown = dailyBreakdown; }
}
