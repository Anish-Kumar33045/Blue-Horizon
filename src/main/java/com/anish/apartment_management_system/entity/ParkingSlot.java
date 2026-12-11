package com.anish.apartment_management_system.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "parking_slot", indexes = {
        @Index(name = "idx_parking_slot_number", columnList = "slot_number", unique = true)
})
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slot_number", nullable = false, unique = true, length = 20)
    private String slotNumber;

    @Column(nullable = false)
    private boolean occupied = false;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "flat_id", nullable = false, unique = true)
    private Flat flat;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSlotNumber() { return slotNumber; }
    public void setSlotNumber(String slotNumber) { this.slotNumber = slotNumber; }

    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    public Flat getFlat() { return flat; }
    public void setFlat(Flat flat) { this.flat = flat; }
}
