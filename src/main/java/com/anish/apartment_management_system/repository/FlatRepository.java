package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.Flat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FlatRepository extends JpaRepository<Flat, Long> {

    @EntityGraph(attributePaths = {"block"})
    List<Flat> findByBlockId(Long blockId);

    @EntityGraph(attributePaths = {"block"})
    @Override
    List<Flat> findAll();

    @EntityGraph(attributePaths = {"block"})
    Optional<Flat> findById(Long id);

    Optional<Flat> findByFlatNumberIgnoreCase(String flatNumber);

    @EntityGraph(attributePaths = {"block"})
    List<Flat> findByOccupiedFalse();

    long countByOccupiedTrue();
}
