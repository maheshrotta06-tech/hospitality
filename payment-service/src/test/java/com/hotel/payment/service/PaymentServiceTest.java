package com.hotel.payment.service;

import com.hotel.payment.client.BookingServiceClient;
import com.hotel.payment.dto.BookingResponse;
import com.hotel.payment.dto.PaymentRequest;
import com.hotel.payment.dto.PaymentResponse;
import com.hotel.payment.entity.Payment;
import com.hotel.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private BookingServiceClient bookingServiceClient;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PaymentRequest(10L, BigDecimal.valueOf(250.00), "CREDIT_CARD", "IDEMP-KEY-999");
    }

    @Test
    void testProcessPayment_Success() {
        when(paymentRepository.existsByIdempotencyKey("IDEMP-KEY-999")).thenReturn(false);
        when(paymentRepository.existsByBookingIdAndPaymentStatus(10L, "SUCCESS")).thenReturn(false);

        Payment savedPayment = new Payment("PAY-TEST1234", 10L, BigDecimal.valueOf(250.00), "CREDIT_CARD", "SUCCESS", "IDEMP-KEY-999");
        savedPayment.setId(1L);
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        BookingResponse bookingResp = new BookingResponse();
        bookingResp.setId(10L);
        bookingResp.setBookingStatus("CONFIRMED");
        when(bookingServiceClient.confirmBooking(10L)).thenReturn(bookingResp);

        PaymentResponse response = paymentService.processPayment(validRequest);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getPaymentStatus());
        assertEquals("IDEMP-KEY-999", response.getIdempotencyKey());
        assertEquals(BigDecimal.valueOf(250.00), response.getAmount());
        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(bookingServiceClient, times(1)).confirmBooking(10L);
    }

    @Test
    void testProcessPayment_DuplicateIdempotencyKey_ThrowsConflict() {
        // When transaction with same idempotency key was already recorded
        when(paymentRepository.existsByIdempotencyKey("IDEMP-KEY-999")).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            paymentService.processPayment(validRequest);
        });

        assertTrue(ex.getMessage().contains("Duplicate Payment"));
        verify(paymentRepository, never()).save(any(Payment.class));
        verify(bookingServiceClient, never()).confirmBooking(anyLong());
    }

    @Test
    void testProcessPayment_AlreadyPaidBooking_ThrowsConflict() {
        // When booking is already marked as SUCCESS
        when(paymentRepository.existsByIdempotencyKey("IDEMP-KEY-999")).thenReturn(false);
        when(paymentRepository.existsByBookingIdAndPaymentStatus(10L, "SUCCESS")).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            paymentService.processPayment(validRequest);
        });

        assertTrue(ex.getMessage().contains("Duplicate Payment"));
        verify(paymentRepository, never()).save(any(Payment.class));
    }
}
