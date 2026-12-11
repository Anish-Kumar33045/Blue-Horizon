package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.*;
import com.anish.apartment_management_system.entity.enums.AuthProvider;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.exception.BadRequestException;
import com.anish.apartment_management_system.exception.ForbiddenException;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.*;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class ResidentService {

    private final ResidentRepository residentRepository;
    private final UserRepository userRepository;
    private final FlatRepository flatRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final VisitorRequestRepository visitorRequestRepository;
    private final PasswordEncoder passwordEncoder;

    public ResidentService(
            ResidentRepository residentRepository,
            UserRepository userRepository,
            FlatRepository flatRepository,
            ParkingSlotRepository parkingSlotRepository,
            ServiceRequestRepository serviceRequestRepository,
            VisitorRequestRepository visitorRequestRepository,
            PasswordEncoder passwordEncoder) {
        this.residentRepository = residentRepository;
        this.userRepository = userRepository;
        this.flatRepository = flatRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.visitorRequestRepository = visitorRequestRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> listAll() {
        return listAll(null, null);
    }

    @Transactional(readOnly = true)
    public List<ResidentResponse> listAll(String name, String ownershipType) {
        String nameFilter = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        String typeFilter = ownershipType == null ? "" : ownershipType.trim().toUpperCase(Locale.ROOT);
        return residentRepository.findAll().stream()
                .filter(r -> nameFilter.isBlank()
                        || (r.getUser().getFullName() != null
                            && r.getUser().getFullName().toLowerCase(Locale.ROOT).contains(nameFilter)))
                .filter(r -> typeFilter.isBlank()
                        || (r.getOwnershipType() != null
                            && r.getOwnershipType().equalsIgnoreCase(typeFilter)))
                .map(r -> ResidentResponse.from(r, parkingFor(r.getFlat().getId())))
                .toList();
}

    @Transactional(readOnly = true)
    public List<UnassignedUserResponse> listUnassignedResidentUsers() {
        return userRepository.findActiveWithoutResidentProfile(Role.RESIDENT).stream()
                .map(UnassignedUserResponse::from)
                .toList();
    }

    public ResidentResponse getById(Long id) {
        Resident resident = findResident(id);
        return ResidentResponse.from(resident, parkingFor(resident.getFlat().getId()));
    }

    @Transactional(readOnly = true)
    public ResidentResponse getMyProfile(UserPrincipal principal) {
        Resident resident = residentRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found. Assign a vacant flat first."));
        return ResidentResponse.from(resident, parkingFor(resident.getFlat().getId()));
    }

    @Transactional
    public ResidentResponse create(CreateResidentRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(Role.RESIDENT);
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setEmailVerified(true);
        user = userRepository.save(user);

        return attachUserToFlat(
                user,
                request.getFlatId(),
                request.getOwnershipType(),
                request.getMoveInDate()
        );
    }

    @Transactional
    public ResidentResponse assignExisting(AssignExistingResidentRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.RESIDENT) {
            throw new BadRequestException("Only resident accounts can be assigned a flat");
        }
        if (!user.isActive()) {
            throw new BadRequestException("Account is inactive");
        }
        return attachUserToFlat(user, request.getFlatId(), request.getOwnershipType(), LocalDate.now());
    }

    @Transactional
    public ResidentResponse claimFlat(UserPrincipal principal, ClaimFlatRequest request) {
        if (principal.getRole() != Role.RESIDENT) {
            throw new ForbiddenException("Only residents can claim a flat");
        }
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return attachUserToFlat(user, request.getFlatId(), request.getOwnershipType(), LocalDate.now());
    }

    @Transactional
    public ResidentResponse attachUserToFlat(User user, Long flatId, String ownershipType, LocalDate moveInDate) {
        if (residentRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("This account is already assigned to a flat");
        }
        Flat flat = requireVacantFlat(flatId);

        Resident resident = new Resident();
        resident.setUser(user);
        resident.setFlat(flat);
        resident.setMoveInDate(moveInDate != null ? moveInDate : LocalDate.now());
        resident.setOwnershipType(normalizeOwnershipType(ownershipType, "OWNER"));
        resident = residentRepository.save(resident);

        occupyFlatAndParking(flat);
        return ResidentResponse.from(resident, parkingFor(flat.getId()));
    }

    public Flat requireVacantFlat(Long flatId) {
        Flat flat = flatRepository.findById(flatId)
                .orElseThrow(() -> new ResourceNotFoundException("Flat not found"));
        if (flat.isOccupied() || residentRepository.existsByFlatId(flat.getId())) {
            throw new BadRequestException("Flat is already occupied");
        }
        return flat;
    }

    @Transactional
    public ResidentResponse update(Long id, UpdateResidentRequest request) {
        Resident resident = findResident(id);
        User user = resident.getUser();

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
            if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
                throw new BadRequestException("Email already registered");
            }
            user.setEmail(email);
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 8) {
                throw new BadRequestException("Password must be at least 8 characters");
            }
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        userRepository.save(user);

        if (request.getOwnershipType() != null && !request.getOwnershipType().isBlank()) {
            resident.setOwnershipType(normalizeOwnershipType(request.getOwnershipType(), resident.getOwnershipType()));
        }
        if (request.getMoveInDate() != null) {
            resident.setMoveInDate(request.getMoveInDate());
        }
        if (request.getFlatId() != null && !request.getFlatId().equals(resident.getFlat().getId())) {
            Flat oldFlat = resident.getFlat();
            Flat newFlat = requireVacantFlat(request.getFlatId());
            freeFlatAndParking(oldFlat);
            occupyFlatAndParking(newFlat);
            resident.setFlat(newFlat);
        }
        resident = residentRepository.save(resident);
        return ResidentResponse.from(resident, parkingFor(resident.getFlat().getId()));
    }

    @Transactional
    public void delete(Long id) {
        Resident resident = findResident(id);
        Flat flat = resident.getFlat();
        User user = resident.getUser();
        String email = user.getEmail();

        visitorRequestRepository.deleteByResidentId(resident.getId());
        serviceRequestRepository.deleteByResidentId(resident.getId());

        freeFlatAndParking(flat);
        residentRepository.delete(resident);
        userRepository.delete(user);
    }

    public void assertOwnsResident(UserPrincipal principal, Long residentId) {
        if (principal.getRole() == Role.ADMIN) {
            return;
        }
        Resident mine = residentRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ForbiddenException("Resident profile not found"));
        if (!mine.getId().equals(residentId)) {
            throw new ForbiddenException("You can only access your own data");
        }
    }

    public Resident requireCurrentResident(UserPrincipal principal) {
        return residentRepository.findByUserId(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resident profile not found. Assign a vacant flat first."));
    }

    private void freeFlatAndParking(Flat flat) {
        ParkingSlot parking = parkingFor(flat.getId());
        if (parking != null) {
            parking.setOccupied(false);
            parkingSlotRepository.save(parking);
        }
        flat.setOccupied(false);
        flatRepository.save(flat);
    }

    private void occupyFlatAndParking(Flat flat) {
        flat.setOccupied(true);
        flatRepository.save(flat);
        ParkingSlot parking = parkingFor(flat.getId());
        if (parking != null) {
            parking.setOccupied(true);
            parkingSlotRepository.save(parking);
        }
    }

    private Resident findResident(Long id) {
        return residentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));
    }

    private ParkingSlot parkingFor(Long flatId) {
        return parkingSlotRepository.findByFlatId(flatId).orElse(null);
    }

    private String normalizeOwnershipType(String ownershipType, String defaultValue) {
        if (ownershipType == null || ownershipType.isBlank()) {
            return defaultValue;
        }
        String type = ownershipType.trim().toUpperCase(Locale.ROOT);
        if (!type.equals("OWNER") && !type.equals("TENANT")) {
            throw new BadRequestException("Ownership type must be OWNER or TENANT");
        }
        return type;
    }
}
