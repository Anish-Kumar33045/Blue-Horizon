package com.anish.apartment_management_system.repository;

import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            select u from User u
            where u.role = :role and u.active = true
              and u.id not in (select r.user.id from Resident r)
            order by u.fullName
            """)
    List<User> findActiveWithoutResidentProfile(Role role);
}
