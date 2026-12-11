package com.anish.apartment_management_system.controller;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.service.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ApartmentService apartmentService;
    private final ResidentService residentService;
    private final StaffService staffService;
    private final ServiceRequestService serviceRequestService;
    private final NoticeService noticeService;
    private final VisitorService visitorService;

    public AdminController(
            ApartmentService apartmentService,
            ResidentService residentService,
            StaffService staffService,
            ServiceRequestService serviceRequestService,
            NoticeService noticeService,
            VisitorService visitorService) {
        this.apartmentService = apartmentService;
        this.residentService = residentService;
        this.staffService = staffService;
        this.serviceRequestService = serviceRequestService;
        this.noticeService = noticeService;
        this.visitorService = visitorService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> dashboard() {
        return ResponseEntity.ok(apartmentService.dashboardStats());
    }

    @GetMapping("/apartment")
    public ResponseEntity<ApartmentResponse> getApartment() {
        return ResponseEntity.ok(apartmentService.getApartment());
    }

    @PutMapping("/apartment")
    public ResponseEntity<ApartmentResponse> updateApartment(@Valid @RequestBody ApartmentRequest request) {
        return ResponseEntity.ok(apartmentService.updateApartment(request));
    }

    @GetMapping("/blocks")
    public ResponseEntity<List<BlockResponse>> blocks() {
        return ResponseEntity.ok(apartmentService.listBlocks());
    }

    @GetMapping("/flats")
    public ResponseEntity<List<FlatResponse>> flats(
            @RequestParam(required = false) Long blockId,
            @RequestParam(required = false) Boolean occupied,
            @RequestParam(required = false) Integer floor) {
        return ResponseEntity.ok(apartmentService.listFlats(blockId, occupied, floor));
    }

    @GetMapping("/flats/{id}")
    public ResponseEntity<FlatResponse> flat(@PathVariable Long id) {
        return ResponseEntity.ok(apartmentService.getFlat(id));
    }

    @GetMapping("/parking")
    public ResponseEntity<List<ParkingSlotResponse>> parking() {
        return ResponseEntity.ok(apartmentService.listParkingSlots(null));
    }

    @GetMapping("/residents")
    public ResponseEntity<List<ResidentResponse>> residents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(residentService.listAll(name, type));
    }

    @PostMapping("/residents")
    public ResponseEntity<ResidentResponse> createResident(@Valid @RequestBody CreateResidentRequest request) {
        return ResponseEntity.ok(residentService.create(request));
    }

    @PutMapping("/residents/{id}")
    public ResponseEntity<ResidentResponse> updateResident(
            @PathVariable Long id,
            @RequestBody UpdateResidentRequest request) {
        return ResponseEntity.ok(residentService.update(id, request));
    }

    @DeleteMapping("/residents/{id}")
    public ResponseEntity<Void> deleteResident(@PathVariable Long id) {
        residentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/staff")
    public ResponseEntity<List<StaffResponse>> staff() {
        return ResponseEntity.ok(staffService.listAll());
    }

    @GetMapping("/staff/by-department")
    public ResponseEntity<List<StaffResponse>> staffByDepartment(
            @RequestParam String department) {
        return ResponseEntity.ok(staffService.listByDepartment(department));
    }

    @PostMapping("/staff")
    public ResponseEntity<StaffResponse> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.ok(staffService.create(request));
    }

    @DeleteMapping("/staff/{id}")
    public ResponseEntity<Void> deactivateStaff(@PathVariable Long id) {
        staffService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/staff/{id}/activate")
    public ResponseEntity<Void> activateStaff(@PathVariable Long id) {
        staffService.reactivate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/service-requests")
    public ResponseEntity<List<ServiceRequestResponse>> serviceRequests(
            @RequestParam(required = false) Long staffId,
            @RequestParam(required = false) String flatNumber,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        return ResponseEntity.ok(serviceRequestService.listFiltered(staffId, flatNumber, fromDate, toDate));
    }

    @PostMapping("/service-requests/{id}/assign")
    public ResponseEntity<ServiceRequestResponse> assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.assign(id, request));
    }

    @GetMapping("/notices")
    public ResponseEntity<List<NoticeResponse>> notices() {
        return ResponseEntity.ok(noticeService.listAll());
    }

    @PostMapping("/notices")
    public ResponseEntity<NoticeResponse> createNotice(
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            com.anish.apartment_management_system.security.UserPrincipal principal,
            @Valid @RequestBody NoticeRequest request) {
        return ResponseEntity.ok(noticeService.create(principal, request));
    }

    @PutMapping("/notices/{id}")
    public ResponseEntity<NoticeResponse> updateNotice(
            @PathVariable Long id,
            @Valid @RequestBody NoticeRequest request) {
        return ResponseEntity.ok(noticeService.update(id, request));
    }

    @DeleteMapping("/notices/{id}")
    public ResponseEntity<Void> deleteNotice(@PathVariable Long id) {
        noticeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/visitors")
    public ResponseEntity<List<VisitorRequestResponse>> visitors(
            @RequestParam(required = false) String flatNumber,
            @RequestParam(required = false) Long flatId,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) String yearMonth) {
        LocalDate from = fromDate;
        LocalDate to = toDate;
        if (yearMonth != null && !yearMonth.isBlank()) {
            YearMonth month = YearMonth.parse(yearMonth);
            from = month.atDay(1);
            to = month.atEndOfMonth();
        }
        return ResponseEntity.ok(visitorService.listFiltered(flatNumber, flatId, date, from, to));
    }

    @DeleteMapping("/visitors")
    public ResponseEntity<Void> clearVisitors(
            @RequestParam(required = false) String flatNumber,
            @RequestParam(required = false) Long flatId,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) String yearMonth) {
        LocalDate from = fromDate;
        LocalDate to = toDate;
        if (yearMonth != null && !yearMonth.isBlank()) {
            YearMonth month = YearMonth.parse(yearMonth);
            from = month.atDay(1);
            to = month.atEndOfMonth();
        }
        visitorService.clearHistory(flatNumber, flatId, date, from, to);
        return ResponseEntity.noContent().build();
    }
}
