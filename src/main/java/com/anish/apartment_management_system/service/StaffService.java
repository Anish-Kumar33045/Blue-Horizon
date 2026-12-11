package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos;
import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.enums.AuthProvider;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.Staff;
import com.anish.apartment_management_system.entity.User;
import com.anish.apartment_management_system.exception.BadRequestException;
import com.anish.apartment_management_system.exception.ForbiddenException;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.StaffRepository;
import com.anish.apartment_management_system.repository.UserRepository;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            StaffRepository staffRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<StaffResponse> listAll() {
        return staffRepository.findAll().stream().map(StaffResponse::from).toList();
    }

    public StaffResponse getById(Long id) {
        return StaffResponse.from(findStaff(id));
    }

    public StaffResponse getMyProfile(UserPrincipal principal) {
        Staff staff = staffRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
        return StaffResponse.from(staff);
    }

    public List<StaffResponse> listByDepartment(String department) {
        return staffRepository.findByDepartmentIgnoreCase(department).stream()
                .map(StaffResponse::from)
                .toList();
    }

    @Transactional
    public StaffResponse create(CreateStaffRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(Role.STAFF);
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setEmailVerified(true);
        user = userRepository.save(user);

        Staff staff = new Staff();
        staff.setUser(user);
        staff.setDepartment(request.getDepartment());
        staff.setDesignation(request.getDesignation());
        staff.setJoinDate(request.getJoinDate() != null ? request.getJoinDate() : LocalDate.now());
        return StaffResponse.from(staffRepository.save(staff));
    }

    @Transactional
    public void deactivate(Long id) {
        Staff staff = findStaff(id);
        User user = staff.getUser();
        user.setActive(false);
        userRepository.save(user);
    }

    @Transactional
    public void reactivate(Long id) {
        Staff staff = findStaff(id);
        User user = staff.getUser();
        user.setActive(true);
        userRepository.save(user);
    }

    public Staff requireCurrentStaff(UserPrincipal principal) {
        return staffRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
    }

    public Staff requireGateSecurity(UserPrincipal principal) {
        Staff staff = requireCurrentStaff(principal);
        if (!isGateSecurity(staff)) {
            throw new ForbiddenException("Only gate security can send visitor requests to flats");
        }
        return staff;
    }

    public boolean isGateSecurity(Staff staff) {
        return Dtos.isGateSecurity(staff.getDepartment(), staff.getDesignation());
    }

    public Staff findStaff(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
    }
}
