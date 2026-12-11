package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.*;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.enums.ServiceCategory;
import com.anish.apartment_management_system.entity.enums.ServiceRequestStatus;
import com.anish.apartment_management_system.exception.BadRequestException;
import com.anish.apartment_management_system.exception.ForbiddenException;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.ServiceRequestRepository;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ServiceRequestService {

    private static final Map<ServiceRequestStatus, Set<ServiceRequestStatus>> ALLOWED = new EnumMap<>(ServiceRequestStatus.class);

    // Maps each ServiceCategory to the expected staff department name (case-insensitive substring match)
    private static final Map<ServiceCategory, String> CATEGORY_DEPT = new EnumMap<>(ServiceCategory.class);

    static {
        ALLOWED.put(ServiceRequestStatus.OPEN, Set.of(ServiceRequestStatus.ASSIGNED));
        ALLOWED.put(ServiceRequestStatus.ASSIGNED, Set.of(ServiceRequestStatus.IN_PROGRESS));
        ALLOWED.put(ServiceRequestStatus.IN_PROGRESS, Set.of(ServiceRequestStatus.COMPLETED));
        ALLOWED.put(ServiceRequestStatus.COMPLETED, Set.of());

        CATEGORY_DEPT.put(ServiceCategory.PLUMBING, "plumbing");
        CATEGORY_DEPT.put(ServiceCategory.ELECTRICAL, "electric");
        CATEGORY_DEPT.put(ServiceCategory.HOUSEKEEPING, "housekeeping");
        CATEGORY_DEPT.put(ServiceCategory.SECURITY, "security");
        CATEGORY_DEPT.put(ServiceCategory.MAINTENANCE, "maintenance");
        CATEGORY_DEPT.put(ServiceCategory.OTHER, "others");
    }

    private final ServiceRequestRepository serviceRequestRepository;
    private final ResidentService residentService;
    private final StaffService staffService;

    public ServiceRequestService(
            ServiceRequestRepository serviceRequestRepository,
            ResidentService residentService,
            StaffService staffService) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.residentService = residentService;
        this.staffService = staffService;
    }

    public List<ServiceRequestResponse> listAll() {
        return listFiltered(null, null, null, null);
    }

    public List<ServiceRequestResponse> listFiltered(Long staffId, String flatNumber, LocalDate fromDate, LocalDate toDate) {
        ZoneId zone = ZoneId.systemDefault();
        Instant from = fromDate == null ? null : fromDate.atStartOfDay(zone).toInstant();
        Instant to = toDate == null ? null : toDate.plusDays(1).atStartOfDay(zone).toInstant();
        String flatFilter = flatNumber == null ? "" : flatNumber.trim().toLowerCase();
        return serviceRequestRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(sr -> staffId == null
                        || (sr.getAssignedStaff() != null && sr.getAssignedStaff().getId().equals(staffId)))
                .filter(sr -> flatFilter.isBlank()
                        || (sr.getResident().getFlat().getFlatNumber() != null
                            && sr.getResident().getFlat().getFlatNumber().toLowerCase().contains(flatFilter)))
                .filter(sr -> from == null || !sr.getCreatedAt().isBefore(from))
                .filter(sr -> to == null || sr.getCreatedAt().isBefore(to))
                .map(ServiceRequestResponse::from)
                .toList();
    }

    public List<ServiceRequestResponse> listMine(UserPrincipal principal) {
        Resident resident = residentService.requireCurrentResident(principal);
        return serviceRequestRepository.findByResidentIdOrderByCreatedAtDesc(resident.getId()).stream()
                .map(ServiceRequestResponse::from)
                .toList();
    }

    public List<ServiceRequestResponse> listAssignedToMe(UserPrincipal principal) {
        return listAssignedToMe(principal, null, null, null);
    }

    public List<ServiceRequestResponse> listAssignedToMe(
            UserPrincipal principal,
            String flatNumber,
            LocalDate fromDate,
            LocalDate toDate) {
        Staff staff = staffService.requireCurrentStaff(principal);
        return listFiltered(staff.getId(), flatNumber, fromDate, toDate);
    }

    @Transactional
    public ServiceRequestResponse create(UserPrincipal principal, CreateServiceRequest request) {
        Resident resident = residentService.requireCurrentResident(principal);
        ServiceRequest sr = new ServiceRequest();
        sr.setTitle(request.getTitle());
        sr.setDescription(request.getDescription());
        sr.setCategory(request.getCategory());
        sr.setStatus(ServiceRequestStatus.OPEN);
        sr.setResident(resident);
        return ServiceRequestResponse.from(serviceRequestRepository.save(sr));
    }

    @Transactional
    public ServiceRequestResponse updateMine(UserPrincipal principal, Long id, CreateServiceRequest request) {
        Resident resident = residentService.requireCurrentResident(principal);
        ServiceRequest sr = find(id);
        if (!sr.getResident().getId().equals(resident.getId())) {
            throw new ForbiddenException("You can only edit your own service requests");
        }
        if (sr.getStatus() != ServiceRequestStatus.OPEN) {
            throw new BadRequestException("Only OPEN requests can be edited");
        }
        sr.setTitle(request.getTitle());
        sr.setDescription(request.getDescription());
        sr.setCategory(request.getCategory());
        return ServiceRequestResponse.from(serviceRequestRepository.save(sr));
    }

    @Transactional
    public ServiceRequestResponse assign(Long id, AssignServiceRequest request) {
        ServiceRequest sr = find(id);
        if (sr.getStatus() != ServiceRequestStatus.OPEN && sr.getStatus() != ServiceRequestStatus.ASSIGNED) {
            throw new BadRequestException("Only OPEN or already ASSIGNED requests can be (re)assigned");
        }
        Staff staff = staffService.findStaff(request.getStaffId());
        if (!staff.getUser().isActive()) {
            throw new BadRequestException("Cannot assign work to inactive staff");
        }
        if (staffService.isGateSecurity(staff)) {
            throw new BadRequestException("Gate security cannot be assigned service work");
        }

        // Validate department matches the service request category
        String requiredDept = CATEGORY_DEPT.get(sr.getCategory());
        String staffDept = staff.getDepartment() == null ? "" : staff.getDepartment().toLowerCase();
        if (requiredDept != null && !staffDept.contains(requiredDept)) {
            throw new BadRequestException(
                "Staff department '" + staff.getDepartment() + "' does not match required department for category '" + sr.getCategory() + "'. Please assign staff from the correct department."
            );
        }

        sr.setAssignedStaff(staff);
        if (sr.getStatus() == ServiceRequestStatus.OPEN) {
            validateTransition(sr.getStatus(), ServiceRequestStatus.ASSIGNED);
            sr.setStatus(ServiceRequestStatus.ASSIGNED);
        }
        return ServiceRequestResponse.from(serviceRequestRepository.save(sr));
    }

    @Transactional
    public ServiceRequestResponse updateStatus(UserPrincipal principal, Long id, UpdateServiceStatusRequest request) {
        ServiceRequest sr = find(id);
        ServiceRequestStatus next = request.getStatus();
        validateTransition(sr.getStatus(), next);

        if (principal.getRole() == Role.STAFF) {
            Staff staff = staffService.requireCurrentStaff(principal);
            if (sr.getAssignedStaff() == null || !sr.getAssignedStaff().getId().equals(staff.getId())) {
                throw new ForbiddenException("You can only update requests assigned to you");
            }
            if (next != ServiceRequestStatus.IN_PROGRESS && next != ServiceRequestStatus.COMPLETED) {
                throw new BadRequestException("Staff can move requests to IN_PROGRESS or COMPLETED only");
            }
        }

        sr.setStatus(next);
        return ServiceRequestResponse.from(serviceRequestRepository.save(sr));
    }

    public ServiceRequestResponse get(Long id) {
        return ServiceRequestResponse.from(find(id));
    }

    private ServiceRequest find(Long id) {
        return serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found"));
    }

    private void validateTransition(ServiceRequestStatus current, ServiceRequestStatus next) {
        Set<ServiceRequestStatus> allowed = ALLOWED.getOrDefault(current, Set.of());
        if (!allowed.contains(next)) {
            throw new BadRequestException("Invalid status transition from " + current + " to " + next);
        }
    }
}
