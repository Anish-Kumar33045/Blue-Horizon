package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.ServiceRequest;
import com.anish.apartment_management_system.entity.enums.ServiceRequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "assignedStaff", "assignedStaff.user"})
    List<ServiceRequest> findByResidentIdOrderByCreatedAtDesc(Long residentId);

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "assignedStaff", "assignedStaff.user"})
    List<ServiceRequest> findByAssignedStaffIdOrderByCreatedAtDesc(Long staffId);

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "assignedStaff", "assignedStaff.user"})
    List<ServiceRequest> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "assignedStaff", "assignedStaff.user"})
    Optional<ServiceRequest> findById(Long id);

    long countByStatusNot(ServiceRequestStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ServiceRequest s where s.resident.id = :residentId")
    void deleteByResidentId(@Param("residentId") Long residentId);
}
