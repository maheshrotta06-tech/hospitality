package com.hotel.booking.service;

import com.hotel.booking.client.RoomServiceClient;
import com.hotel.booking.dto.AvailabilityResponse;
import com.hotel.booking.dto.BookingRequest;
import com.hotel.booking.dto.BookingResponse;
import com.hotel.booking.dto.PricingResponse;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomServiceClient roomServiceClient;

    public BookingService(BookingRepository bookingRepository, RoomServiceClient roomServiceClient) {
        this.bookingRepository = bookingRepository;
        this.roomServiceClient = roomServiceClient;
    }

    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new IllegalArgumentException("Check-out date must be strictly after check-in date");
        }

        // 1. Overbooking collision prevention check at database level
        long conflicts = bookingRepository.countConflictingBookings(
                request.getRoomId(),
                request.getCheckInDate(),
                request.getCheckOutDate()
        );

        if (conflicts > 0) {
            throw new IllegalStateException("Overbooking Collision: Room " + request.getRoomId() +
                    " is already booked for the selected date range");
        }

        // 2. Inter-service Feign call to check Room Service availability
        AvailabilityResponse availability = roomServiceClient.checkAvailability(
                request.getRoomId(),
                request.getCheckInDate(),
                request.getCheckOutDate()
        );

        if (!availability.isAvailable()) {
            throw new IllegalStateException("Room Unavailable: " + availability.getMessage());
        }

        // 3. Inter-service Feign call to compute Dynamic Pricing
        PricingResponse pricing = roomServiceClient.getPricing(
                request.getRoomId(),
                request.getCheckInDate(),
                request.getCheckOutDate()
        );

        // 4. Reserve date slots in Room Service inventory
        roomServiceClient.updateInventory(
                request.getRoomId(),
                request.getCheckInDate(),
                request.getCheckOutDate(),
                true
        );

        // 5. Create staged booking record in PENDING status
        String bookingRef = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Booking booking = new Booking(
                bookingRef,
                userId,
                request.getRoomId(),
                request.getCheckInDate(),
                request.getCheckOutDate(),
                pricing.getTotalAmount(),
                "PENDING"
        );

        Booking saved = bookingRepository.save(booking);
        return mapToResponse(saved);
    }

    @Transactional
    public BookingResponse confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + bookingId));

        booking.setBookingStatus("CONFIRMED");
        Booking updated = bookingRepository.save(booking);
        return mapToResponse(updated);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, Long userId, String role) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + bookingId));

        boolean isAdmin = "ROLE_ADMIN".equalsIgnoreCase(role);
        if (!isAdmin && !booking.getUserId().equals(userId)) {
            throw new SecurityException("Unauthorized: You do not own this booking");
        }

        booking.setBookingStatus("CANCELLED");
        Booking updated = bookingRepository.save(booking);

        // Release inventory in Room Service
        try {
            roomServiceClient.updateInventory(
                    booking.getRoomId(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    false
            );
        } catch (Exception ignored) {
            // Logged in production
        }

        return mapToResponse(updated);
    }

    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + id));
        return mapToResponse(booking);
    }

    public List<BookingResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    private BookingResponse mapToResponse(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getBookingReference(),
                b.getUserId(),
                b.getRoomId(),
                b.getCheckInDate(),
                b.getCheckOutDate(),
                b.getTotalAmount(),
                b.getBookingStatus(),
                b.getCreatedAt(),
                b.getUpdatedAt()
        );
    }
}
