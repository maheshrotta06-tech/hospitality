package com.hotel.booking.client;

import com.hotel.booking.dto.AvailabilityResponse;
import com.hotel.booking.dto.PricingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@FeignClient(name = "room-service", path = "/api/rooms")
public interface RoomServiceClient {

    @GetMapping("/check-availability")
    AvailabilityResponse checkAvailability(
            @RequestParam("roomId") Long roomId,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut
    );

    @GetMapping("/{id}/price")
    PricingResponse getPricing(
            @PathVariable("id") Long id,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut
    );

    @PutMapping("/{id}/inventory/book")
    String updateInventory(
            @PathVariable("id") Long id,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam("isBooked") boolean isBooked
    );
}
