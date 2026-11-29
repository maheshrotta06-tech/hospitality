package com.hotel.payment.client;

import com.hotel.payment.dto.BookingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "booking-service", path = "/api/bookings")
public interface BookingServiceClient {

    @PutMapping("/{id}/confirm")
    BookingResponse confirmBooking(@PathVariable("id") Long id);
}
