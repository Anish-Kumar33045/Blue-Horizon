package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BlockRepository extends JpaRepository<Block, Long> {
    List<Block> findByApartmentId(Long apartmentId);
    Optional<Block> findByApartmentIdAndNameIgnoreCase(Long apartmentId, String name);
}
