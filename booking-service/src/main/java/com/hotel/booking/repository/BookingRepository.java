package com.hotel.booking.repository;

import com.hotel.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUserId(Long userId);

    List<Booking> findByRoomId(Long roomId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.roomId = :roomId " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED') " +
           "AND b.checkInDate < :checkOut AND b.checkOutDate > :checkIn")
    long countConflictingBookings(@Param("roomId") Long roomId,
                                  @Param("checkIn") LocalDate checkIn,
                                  @Param("checkOut") LocalDate checkOut);
}
