package com.hotel.room.repository;

import com.hotel.room.entity.RoomInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomInventoryRepository extends JpaRepository<RoomInventory, Long> {

    Optional<RoomInventory> findByRoomIdAndInventoryDate(Long roomId, LocalDate inventoryDate);

    List<RoomInventory> findByRoomIdAndInventoryDateBetween(Long roomId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(ri) FROM RoomInventory ri WHERE ri.roomId = :roomId " +
           "AND ri.inventoryDate >= :checkIn AND ri.inventoryDate < :checkOut AND ri.isBooked = true")
    long countBookedDatesForRoom(@Param("roomId") Long roomId,
                                 @Param("checkIn") LocalDate checkIn,
                                 @Param("checkOut") LocalDate checkOut);

    @Query("SELECT COUNT(DISTINCT ri.roomId) FROM RoomInventory ri " +
           "WHERE ri.inventoryDate = :date AND ri.isBooked = true")
    long countBookedRoomsOnDate(@Param("date") LocalDate date);
}
