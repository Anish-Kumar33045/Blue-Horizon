package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.Notice;
import com.anish.apartment_management_system.entity.enums.NoticeVisibility;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    @EntityGraph(attributePaths = {"createdBy"})
    List<Notice> findByVisibilityInOrderByCreatedAtDesc(List<NoticeVisibility> visibilities);

    @EntityGraph(attributePaths = {"createdBy"})
    List<Notice> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"createdBy"})
    Optional<Notice> findById(Long id);
}
