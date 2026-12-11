package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.ParkingSlot;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    @EntityGraph(attributePaths = {"flat"})
    @Override
    List<ParkingSlot> findAll();

    Optional<ParkingSlot> findByFlatId(Long flatId);

    Optional<ParkingSlot> findBySlotNumberIgnoreCase(String slotNumber);
}
