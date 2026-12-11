package com.anish.apartment_management_system.entity;

import com.anish.apartment_management_system.entity.enums.FlatType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "flat", indexes = {
        @Index(name = "idx_flat_number", columnList = "flat_number", unique = true)
})
@Getter
@Setter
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


}
