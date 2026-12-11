package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.VisitorRequest;
import com.anish.apartment_management_system.entity.enums.VisitorRequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VisitorRequestRepository extends JpaRepository<VisitorRequest, Long> {

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "createdByStaff", "createdByStaff.user"})
    List<VisitorRequest> findByResidentIdOrderByCreatedAtDesc(Long residentId);

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "createdByStaff", "createdByStaff.user"})
    List<VisitorRequest> findByStatusOrderByCreatedAtDesc(VisitorRequestStatus status);

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "createdByStaff", "createdByStaff.user"})
    List<VisitorRequest> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"resident", "resident.user", "resident.flat", "createdByStaff", "createdByStaff.user"})
    Optional<VisitorRequest> findById(Long id);

    long countByStatus(VisitorRequestStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from VisitorRequest v where v.resident.id = :residentId")
    void deleteByResidentId(@Param("residentId") Long residentId);
}
