package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.Resident;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResidentRepository extends JpaRepository<Resident, Long> {

    @EntityGraph(attributePaths = {"user", "flat", "flat.block"})
    @Override
    List<Resident> findAll();

    @EntityGraph(attributePaths = {"user", "flat", "flat.block"})
    Optional<Resident> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user", "flat", "flat.block"})
    Optional<Resident> findById(Long id);

    Optional<Resident> findByFlatId(Long flatId);

    boolean existsByFlatId(Long flatId);

    boolean existsByUserId(Long userId);
}
