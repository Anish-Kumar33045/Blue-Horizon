package com.anish.apartment_management_system.controller;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.security.UserPrincipal;
import com.anish.apartment_management_system.service.NoticeService;
import com.anish.apartment_management_system.service.ResidentService;
import com.anish.apartment_management_system.service.ServiceRequestService;
import com.anish.apartment_management_system.service.VisitorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resident")
public class ResidentController {

    private final ResidentService residentService;
    private final ServiceRequestService serviceRequestService;
    private final NoticeService noticeService;
    private final VisitorService visitorService;

    public ResidentController(
            ResidentService residentService,
            ServiceRequestService serviceRequestService,
            NoticeService noticeService,
            VisitorService visitorService) {
        this.residentService = residentService;
        this.serviceRequestService = serviceRequestService;
        this.noticeService = noticeService;
        this.visitorService = visitorService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ResidentResponse> profile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(residentService.getMyProfile(principal));
    }

    @GetMapping("/service-requests")
    public ResponseEntity<List<ServiceRequestResponse>> myRequests(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(serviceRequestService.listMine(principal));
    }

    @PostMapping("/service-requests")
    public ResponseEntity<ServiceRequestResponse> createRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.create(principal, request));
    }

    @PutMapping("/service-requests/{id}")
    public ResponseEntity<ServiceRequestResponse> updateRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CreateServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.updateMine(principal, id, request));
    }

    @GetMapping("/notices")
    public ResponseEntity<List<NoticeResponse>> notices(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(noticeService.listForRole(principal.getRole()));
    }

    @GetMapping("/visitors")
    public ResponseEntity<List<VisitorRequestResponse>> visitors(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(visitorService.listForResident(principal));
    }

    @PostMapping("/visitors/{id}/decide")
    public ResponseEntity<VisitorRequestResponse> decide(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody VisitorDecisionRequest request) {
        return ResponseEntity.ok(visitorService.decide(principal, id, request));
    }
}
