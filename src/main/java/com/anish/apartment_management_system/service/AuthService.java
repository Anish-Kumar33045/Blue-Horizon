package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.*;
import com.anish.apartment_management_system.dto.Dtos;
import com.anish.apartment_management_system.entity.User;
import com.anish.apartment_management_system.exception.BadRequestException;
import com.anish.apartment_management_system.repository.ResidentRepository;
import com.anish.apartment_management_system.repository.StaffRepository;
import com.anish.apartment_management_system.repository.UserRepository;
import com.anish.apartment_management_system.security.JwtTokenProvider;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ResidentRepository residentRepository;
    private final StaffRepository staffRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            ResidentRepository residentRepository,
            StaffRepository staffRepository,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.residentRepository = residentRepository;
        this.staffRepository = staffRepository;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().trim().toLowerCase(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!user.isActive()) {
            throw new BadRequestException("Your account has been deactivated by the administrator. Please contact the administrator to regain access.");
        }
        if (user.getPasswordHash() == null) {
            throw new BadRequestException("This account uses social login. Continue with Google or GitHub.");
        }

        String token = jwtTokenProvider.generateToken(new UserPrincipal(user));
        return AuthResponse.from(token, user);
    }

    public UserResponse me(UserPrincipal principal) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));
        boolean hasResident = residentRepository.existsByUserId(user.getId());
        UserResponse response = UserResponse.from(user, hasResident);
        residentRepository.findByUserId(user.getId()).ifPresent(resident ->
                response.setOwnershipType(resident.getOwnershipType()));
        staffRepository.findByUserId(user.getId()).ifPresent(staff -> {
            response.setDepartment(staff.getDepartment());
            response.setDesignation(staff.getDesignation());
            response.setGateSecurity(Dtos.isGateSecurity(staff.getDepartment(), staff.getDesignation()));
        });
        return response;
    }
}
