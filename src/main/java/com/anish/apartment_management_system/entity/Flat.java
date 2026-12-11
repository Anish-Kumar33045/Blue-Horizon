package com.anish.apartment_management_system.entity;

import com.anish.apartment_management_system.entity.enums.FlatType;
import jakarta.persistence.*;

@Entity
@Table(name = "flat", indexes = {
        @Index(name = "idx_flat_number", columnList = "flat_number", unique = true)
})
public class Flat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "flat_number", nullable = false, unique = true, length = 20)
    private String flatNumber;

    @Column(nullable = false)
    private int floor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FlatType flatType;

    @Column(nullable = false)
    private boolean occupied = false;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "block_id", nullable = false)
    private Block block;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFlatNumber() { return flatNumber; }
    public void setFlatNumber(String flatNumber) { this.flatNumber = flatNumber; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public FlatType getFlatType() { return flatType; }
    public void setFlatType(FlatType flatType) { this.flatType = flatType; }

    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    public Block getBlock() { return block; }
    public void setBlock(Block block) { this.block = block; }
}
