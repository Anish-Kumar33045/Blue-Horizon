package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.*;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.enums.VisitorRequestStatus;
import com.anish.apartment_management_system.exception.BadRequestException;
import com.anish.apartment_management_system.exception.ForbiddenException;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.ResidentRepository;
import com.anish.apartment_management_system.repository.VisitorRequestRepository;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Service
public class VisitorService {

    private final VisitorRequestRepository visitorRequestRepository;
    private final ResidentRepository residentRepository;
    private final StaffService staffService;
    private final ResidentService residentService;

    public VisitorService(
            VisitorRequestRepository visitorRequestRepository,
            ResidentRepository residentRepository,
            StaffService staffService,
            ResidentService residentService) {
        this.visitorRequestRepository = visitorRequestRepository;
        this.residentRepository = residentRepository;
        this.staffService = staffService;
        this.residentService = residentService;
    }

    public List<VisitorRequestResponse> listAll() {
        return listFiltered(null, null, null, null, null);
    }

    public List<VisitorRequestResponse> listFiltered(
            String flatNumber,
            Long flatId,
            LocalDate date,
            LocalDate fromDate,
            LocalDate toDate) {
        return filterRequests(flatNumber, flatId, date, fromDate, toDate).stream()
                .map(VisitorRequestResponse::from)
                .toList();
    }

    private List<VisitorRequest> filterRequests(
            String flatNumber,
            Long flatId,
            LocalDate date,
            LocalDate fromDate,
            LocalDate toDate) {
        ZoneId zone = ZoneId.systemDefault();
        Instant from = null;
        Instant to = null;
        if (date != null) {
            from = date.atStartOfDay(zone).toInstant();
            to = date.plusDays(1).atStartOfDay(zone).toInstant();
        } else {
            if (fromDate != null) {
                from = fromDate.atStartOfDay(zone).toInstant();
            }
            if (toDate != null) {
                to = toDate.plusDays(1).atStartOfDay(zone).toInstant();
            }
        }
        String flatFilter = flatNumber == null ? "" : flatNumber.trim().toLowerCase(Locale.ROOT);
        Instant fromBound = from;
        Instant toBound = to;
        return visitorRequestRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(v -> flatId == null || v.getResident().getFlat().getId().equals(flatId))
                .filter(v -> flatFilter.isBlank()
                        || (v.getResident().getFlat().getFlatNumber() != null
                            && v.getResident().getFlat().getFlatNumber().toLowerCase(Locale.ROOT).contains(flatFilter)))
                .filter(v -> fromBound == null || !v.getCreatedAt().isBefore(fromBound))
                .filter(v -> toBound == null || v.getCreatedAt().isBefore(toBound))
                .toList();
    }

    public List<VisitorRequestResponse> listPending() {
        return visitorRequestRepository.findByStatusOrderByCreatedAtDesc(VisitorRequestStatus.PENDING).stream()
                .map(VisitorRequestResponse::from)
                .toList();
    }

    public List<VisitorRequestResponse> listForResident(UserPrincipal principal) {
        Resident resident = residentService.requireCurrentResident(principal);
        return visitorRequestRepository.findByResidentIdOrderByCreatedAtDesc(resident.getId()).stream()
                .map(VisitorRequestResponse::from)
                .toList();
    }

    @Transactional
    public VisitorRequestResponse create(UserPrincipal principal, CreateVisitorRequest request) {
        Staff staff = staffService.requireGateSecurity(principal);
        Resident resident = residentRepository.findById(request.getResidentId())
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found"));

        VisitorRequest visitorRequest = new VisitorRequest();
        visitorRequest.setVisitorName(request.getVisitorName());
        visitorRequest.setVisitorPhone(request.getVisitorPhone());
        visitorRequest.setPurpose(request.getPurpose());
        visitorRequest.setResident(resident);
        visitorRequest.setCreatedByStaff(staff);
        visitorRequest.setStatus(VisitorRequestStatus.PENDING);
        return VisitorRequestResponse.from(visitorRequestRepository.save(visitorRequest));
    }

    @Transactional
    public void clearHistory() {
        visitorRequestRepository.deleteAll();
    }

    @Transactional
    public void clearHistory(
            String flatNumber,
            Long flatId,
            LocalDate date,
            LocalDate fromDate,
            LocalDate toDate) {
        List<VisitorRequest> matches = filterRequests(flatNumber, flatId, date, fromDate, toDate);
        if (matches.isEmpty()) {
            return;
        }
        visitorRequestRepository.deleteAllInBatch(matches);
    }

    @Transactional
    public VisitorRequestResponse decide(UserPrincipal principal, Long id, VisitorDecisionRequest request) {
        VisitorRequest visitorRequest = visitorRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Visitor request not found"));

        if (visitorRequest.getStatus() != VisitorRequestStatus.PENDING) {
            throw new BadRequestException("Visitor request already decided");
        }

        VisitorRequestStatus decision = request.getDecision();
        if (decision != VisitorRequestStatus.ACCEPTED && decision != VisitorRequestStatus.DENIED) {
            throw new BadRequestException("Decision must be ACCEPTED or DENIED");
        }

        Resident mine = residentService.requireCurrentResident(principal);
        if (!visitorRequest.getResident().getId().equals(mine.getId()) && principal.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You can only decide your own visitor requests");
        }

        visitorRequest.setStatus(decision);
        visitorRequest.setDecidedAt(Instant.now());
        return VisitorRequestResponse.from(visitorRequestRepository.save(visitorRequest));
    }
}
