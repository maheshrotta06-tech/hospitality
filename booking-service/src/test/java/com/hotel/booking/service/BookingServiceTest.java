package com.hotel.booking.service;

import com.hotel.booking.client.RoomServiceClient;
import com.hotel.booking.dto.AvailabilityResponse;
import com.hotel.booking.dto.BookingRequest;
import com.hotel.booking.dto.BookingResponse;
import com.hotel.booking.dto.PricingResponse;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomServiceClient roomServiceClient;

    @InjectMocks
    private BookingService bookingService;

    private BookingRequest validRequest;
    private LocalDate checkIn;
    private LocalDate checkOut;

    @BeforeEach
    void setUp() {
        checkIn = LocalDate.of(2026, 11, 1);
        checkOut = LocalDate.of(2026, 11, 3);
        validRequest = new BookingRequest(1L, checkIn, checkOut);
    }

    @Test
    void testCreateBooking_Success() {
        when(bookingRepository.countConflictingBookings(1L, checkIn, checkOut)).thenReturn(0L);

        AvailabilityResponse avail = new AvailabilityResponse(1L, checkIn, checkOut, true, "Available");
        when(roomServiceClient.checkAvailability(1L, checkIn, checkOut)).thenReturn(avail);

        PricingResponse pricing = new PricingResponse(1L, checkIn, checkOut, 2,
                BigDecimal.valueOf(100), BigDecimal.valueOf(1.0), BigDecimal.valueOf(200.00), Collections.emptyMap());
        when(roomServiceClient.getPricing(1L, checkIn, checkOut)).thenReturn(pricing);

        when(roomServiceClient.updateInventory(eq(1L), eq(checkIn), eq(checkOut), eq(true))).thenReturn("OK");

        Booking savedBooking = new Booking("BK-12345678", 10L, 1L, checkIn, checkOut, BigDecimal.valueOf(200.00), "PENDING");
        savedBooking.setId(100L);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        BookingResponse response = bookingService.createBooking(10L, validRequest);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("PENDING", response.getBookingStatus());
        assertEquals(BigDecimal.valueOf(200.00), response.getTotalAmount());
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_OverbookingCollision_ThrowsConflict() {
        // When there is already an overlapping booking for this room
        when(bookingRepository.countConflictingBookings(1L, checkIn, checkOut)).thenReturn(1L);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            bookingService.createBooking(10L, validRequest);
        });

        assertTrue(ex.getMessage().contains("Overbooking Collision"));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_InvalidDates_ThrowsBadRequest() {
        BookingRequest badDates = new BookingRequest(1L, checkOut, checkIn); // Check-out before check-in

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            bookingService.createBooking(10L, badDates);
        });

        assertTrue(ex.getMessage().contains("strictly after"));
    }
}
