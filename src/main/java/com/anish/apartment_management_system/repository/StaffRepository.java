package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.Staff;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    @EntityGraph(attributePaths = {"user"})
    @Override
    List<Staff> findAll();

    @EntityGraph(attributePaths = {"user"})
    Optional<Staff> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user"})
    Optional<Staff> findById(Long id);

    @EntityGraph(attributePaths = {"user"})
    List<Staff> findByDepartmentIgnoreCase(String department);
}
