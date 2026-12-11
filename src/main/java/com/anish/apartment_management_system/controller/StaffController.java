package com.anish.apartment_management_system.controller;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.security.UserPrincipal;
import com.anish.apartment_management_system.service.NoticeService;
import com.anish.apartment_management_system.service.ResidentService;
import com.anish.apartment_management_system.service.ServiceRequestService;
import com.anish.apartment_management_system.service.StaffService;
import com.anish.apartment_management_system.service.VisitorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;
    private final ServiceRequestService serviceRequestService;
    private final NoticeService noticeService;
    private final VisitorService visitorService;
    private final ResidentService residentService;

    public StaffController(
            StaffService staffService,
            ServiceRequestService serviceRequestService,
            NoticeService noticeService,
            VisitorService visitorService,
            ResidentService residentService) {
        this.staffService = staffService;
        this.serviceRequestService = serviceRequestService;
        this.noticeService = noticeService;
        this.visitorService = visitorService;
        this.residentService = residentService;
    }

    @GetMapping("/profile")
    public ResponseEntity<StaffResponse> profile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(staffService.getMyProfile(principal));
    }

    @GetMapping("/service-requests")
    public ResponseEntity<List<ServiceRequestResponse>> assigned(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String flatNumber,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        return ResponseEntity.ok(serviceRequestService.listAssignedToMe(principal, flatNumber, fromDate, toDate));
    }

    @PatchMapping("/service-requests/{id}/status")
    public ResponseEntity<ServiceRequestResponse> updateStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody UpdateServiceStatusRequest request) {
        return ResponseEntity.ok(serviceRequestService.updateStatus(principal, id, request));
    }

    @GetMapping("/notices")
    public ResponseEntity<List<NoticeResponse>> notices(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(noticeService.listForRole(principal.getRole()));
    }

    @GetMapping("/residents")
    public ResponseEntity<List<ResidentResponse>> residents(@AuthenticationPrincipal UserPrincipal principal) {
        staffService.requireGateSecurity(principal);
        return ResponseEntity.ok(residentService.listAll());
    }

    @GetMapping("/visitors")
    public ResponseEntity<List<VisitorRequestResponse>> visitors(@AuthenticationPrincipal UserPrincipal principal) {
        staffService.requireGateSecurity(principal);
        return ResponseEntity.ok(visitorService.listAll());
    }

    @GetMapping("/visitors/pending")
    public ResponseEntity<List<VisitorRequestResponse>> pendingVisitors(@AuthenticationPrincipal UserPrincipal principal) {
        staffService.requireGateSecurity(principal);
        return ResponseEntity.ok(visitorService.listPending());
    }

    @PostMapping("/visitors")
    public ResponseEntity<VisitorRequestResponse> createVisitor(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateVisitorRequest request) {
        return ResponseEntity.ok(visitorService.create(principal, request));
    }
}
