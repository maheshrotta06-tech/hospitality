package com.hotel.booking.client;

import com.hotel.booking.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "payment-service", path = "/api/payments")
public interface PaymentServiceClient {

    @GetMapping("/booking/{bookingId}")
    PaymentResponse getPaymentByBookingId(@PathVariable("bookingId") Long bookingId);
}
