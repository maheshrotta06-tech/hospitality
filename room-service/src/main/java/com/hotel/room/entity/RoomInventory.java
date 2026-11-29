package com.hotel.room.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "room_inventory", uniqueConstraints = {
    @UniqueConstraint(name = "uq_room_date", columnNames = {"room_id", "inventory_date"})
})
public class RoomInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "inventory_date", nullable = false)
    private LocalDate inventoryDate;

    @Column(name = "is_booked", nullable = false)
    private Boolean isBooked = false;

    @Column(name = "surge_multiplier", nullable = false, precision = 3, scale = 2)
    private BigDecimal surgeMultiplier = BigDecimal.valueOf(1.00);

    @Column(name = "final_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalPrice;

    public RoomInventory() {}

    public RoomInventory(Long roomId, LocalDate inventoryDate, Boolean isBooked, BigDecimal surgeMultiplier, BigDecimal finalPrice) {
        this.roomId = roomId;
        this.inventoryDate = inventoryDate;
        this.isBooked = isBooked;
        this.surgeMultiplier = surgeMultiplier;
        this.finalPrice = finalPrice;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }

    public LocalDate getInventoryDate() { return inventoryDate; }
    public void setInventoryDate(LocalDate inventoryDate) { this.inventoryDate = inventoryDate; }

    public Boolean getIsBooked() { return isBooked; }
    public void setIsBooked(Boolean isBooked) { this.isBooked = isBooked; }

    public BigDecimal getSurgeMultiplier() { return surgeMultiplier; }
    public void setSurgeMultiplier(BigDecimal surgeMultiplier) { this.surgeMultiplier = surgeMultiplier; }

    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }
}
