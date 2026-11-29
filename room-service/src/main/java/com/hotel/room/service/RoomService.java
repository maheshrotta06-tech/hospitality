package com.hotel.room.service;

import com.hotel.room.dto.AvailabilityResponse;
import com.hotel.room.dto.PricingResponse;
import com.hotel.room.dto.RoomDto;
import com.hotel.room.entity.Room;
import com.hotel.room.entity.RoomInventory;
import com.hotel.room.repository.RoomInventoryRepository;
import com.hotel.room.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomInventoryRepository inventoryRepository;
    private final DynamicPricingService pricingService;

    public RoomService(RoomRepository roomRepository,
                       RoomInventoryRepository inventoryRepository,
                       DynamicPricingService pricingService) {
        this.roomRepository = roomRepository;
        this.inventoryRepository = inventoryRepository;
        this.pricingService = pricingService;
    }

    public List<RoomDto> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }

    public RoomDto getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Room not found with ID: " + id));
        return mapToDto(room);
    }

    @Transactional
    public RoomDto createRoom(RoomDto dto) {
        if (roomRepository.existsByRoomNumber(dto.getRoomNumber())) {
            throw new IllegalArgumentException("Room with number " + dto.getRoomNumber() + " already exists");
        }

        Room room = new Room(
                dto.getRoomNumber(),
                dto.getRoomType(),
                dto.getBasePrice(),
                dto.getCapacity(),
                dto.getStatus(),
                dto.getDescription()
        );

        Room saved = roomRepository.save(room);
        return mapToDto(saved);
    }

    @Transactional
    public RoomDto updateRoom(Long id, RoomDto dto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Room not found with ID: " + id));

        if (dto.getRoomNumber() != null && !dto.getRoomNumber().equals(room.getRoomNumber())) {
            if (roomRepository.existsByRoomNumber(dto.getRoomNumber())) {
                throw new IllegalArgumentException("Room number " + dto.getRoomNumber() + " is already in use");
            }
            room.setRoomNumber(dto.getRoomNumber());
        }

        if (dto.getRoomType() != null) room.setRoomType(dto.getRoomType());
        if (dto.getBasePrice() != null) room.setBasePrice(dto.getBasePrice());
        if (dto.getCapacity() != null) room.setCapacity(dto.getCapacity());
        if (dto.getStatus() != null) room.setStatus(dto.getStatus());
        if (dto.getDescription() != null) room.setDescription(dto.getDescription());

        Room updated = roomRepository.save(room);
        return mapToDto(updated);
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new NoSuchElementException("Room not found with ID: " + id);
        }
        roomRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found with ID: " + roomId));

        if (!"AVAILABLE".equalsIgnoreCase(room.getStatus())) {
            return new AvailabilityResponse(roomId, checkIn, checkOut, false, "Room is currently under maintenance");
        }

        long bookedCount = inventoryRepository.countBookedDatesForRoom(roomId, checkIn, checkOut);
        boolean isAvailable = (bookedCount == 0);

        String message = isAvailable ? "Room is available" : "Room is unavailable for one or more requested dates";
        return new AvailabilityResponse(roomId, checkIn, checkOut, isAvailable, message);
    }

    @Transactional(readOnly = true)
    public PricingResponse calculatePricing(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found with ID: " + roomId));

        int nights = (int) ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) {
            throw new IllegalArgumentException("Check-out date must be strictly after check-in date");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal sumMultipliers = BigDecimal.ZERO;
        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();

        LocalDate current = checkIn;
        while (current.isBefore(checkOut)) {
            BigDecimal multiplier = pricingService.calculateDailyMultiplier(current);
            BigDecimal dailyPrice = room.getBasePrice().multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

            sumMultipliers = sumMultipliers.add(multiplier);
            totalAmount = totalAmount.add(dailyPrice);
            breakdown.put(current.toString(), dailyPrice);

            current = current.plusDays(1);
        }

        BigDecimal avgMultiplier = sumMultipliers.divide(BigDecimal.valueOf(nights), 2, RoundingMode.HALF_UP);

        return new PricingResponse(
                roomId,
                checkIn,
                checkOut,
                nights,
                room.getBasePrice(),
                avgMultiplier,
                totalAmount,
                breakdown
        );
    }

    @Transactional
    public void bookDates(Long roomId, LocalDate checkIn, LocalDate checkOut, boolean isBooked) {
        Room room = roomRepository.findByIdWithLock(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found with ID: " + roomId));

        LocalDate current = checkIn;
        while (current.isBefore(checkOut)) {
            final LocalDate dateSlot = current;
            Optional<RoomInventory> opt = inventoryRepository.findByRoomIdAndInventoryDate(roomId, dateSlot);
            BigDecimal multiplier = pricingService.calculateDailyMultiplier(dateSlot);
            BigDecimal dailyPrice = room.getBasePrice().multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

            RoomInventory inventory = opt.orElseGet(() -> new RoomInventory(roomId, dateSlot, false, multiplier, dailyPrice));
            inventory.setIsBooked(isBooked);
            inventory.setSurgeMultiplier(multiplier);
            inventory.setFinalPrice(dailyPrice);
            inventoryRepository.save(inventory);

            current = current.plusDays(1);
        }
    }

    private RoomDto mapToDto(Room room) {
        return new RoomDto(
                room.getId(),
                room.getRoomNumber(),
                room.getRoomType(),
                room.getBasePrice(),
                room.getCapacity(),
                room.getStatus(),
                room.getDescription()
        );
    }
}
