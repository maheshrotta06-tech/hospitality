package com.hotel.room.service;

import com.hotel.room.repository.RoomInventoryRepository;
import com.hotel.room.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;

@Service
public class DynamicPricingService {

    private final RoomRepository roomRepository;
    private final RoomInventoryRepository inventoryRepository;

    public DynamicPricingService(RoomRepository roomRepository, RoomInventoryRepository inventoryRepository) {
        this.roomRepository = roomRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public BigDecimal calculateDailyMultiplier(LocalDate date) {
        // 1. Occupancy Multiplier
        BigDecimal occupancyMultiplier = calculateOccupancyMultiplier(date);

        // 2. Weekend Multiplier (Friday and Saturday nights)
        BigDecimal weekendMultiplier = BigDecimal.valueOf(1.00);
        DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.FRIDAY || dow == DayOfWeek.SATURDAY) {
            weekendMultiplier = BigDecimal.valueOf(1.25);
        }

        // 3. Seasonal Multiplier (Peak months: December, July, August)
        BigDecimal seasonalMultiplier = BigDecimal.valueOf(1.00);
        Month month = date.getMonth();
        if (month == Month.DECEMBER || month == Month.JULY || month == Month.AUGUST) {
            seasonalMultiplier = BigDecimal.valueOf(1.20);
        }

        return occupancyMultiplier
                .multiply(weekendMultiplier)
                .multiply(seasonalMultiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateOccupancyMultiplier(LocalDate date) {
        long totalRooms = roomRepository.count();
        if (totalRooms == 0) {
            return BigDecimal.valueOf(1.00);
        }

        long bookedRooms = inventoryRepository.countBookedRoomsOnDate(date);
        double occupancyRate = (double) bookedRooms / totalRooms;

        if (occupancyRate > 0.80) {
            return BigDecimal.valueOf(1.50); // 50% surge
        } else if (occupancyRate >= 0.50) {
            return BigDecimal.valueOf(1.20); // 20% surge
        } else {
            return BigDecimal.valueOf(1.00); // Base
        }
    }

    public BigDecimal calculateDailyPrice(BigDecimal basePrice, LocalDate date) {
        BigDecimal multiplier = calculateDailyMultiplier(date);
        return basePrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
