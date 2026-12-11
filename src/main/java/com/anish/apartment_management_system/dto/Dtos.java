package com.anish.apartment_management_system.dto;

import com.anish.apartment_management_system.entity.*;
import com.anish.apartment_management_system.entity.enums.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;

public final class Dtos {

    private Dtos() {}

    public static class ApartmentRequest {
        @NotBlank private String name;
        private String address;
        private String description;
        private String contactPhone;
        private String contactEmail;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getContactPhone() { return contactPhone; }
        public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
        public String getContactEmail() { return contactEmail; }
        public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    }

    public static class ApartmentResponse {
        public Long id;
        public String name;
        public String address;
        public String description;
        public String contactPhone;
        public String contactEmail;

        public static ApartmentResponse from(Apartment a) {
            ApartmentResponse r = new ApartmentResponse();
            r.id = a.getId();
            r.name = a.getName();
            r.address = a.getAddress();
            r.description = a.getDescription();
            r.contactPhone = a.getContactPhone();
            r.contactEmail = a.getContactEmail();
            return r;
        }
    }

    public static class BlockResponse {
        public Long id;
        public String name;
        public int totalFloors;
        public Long apartmentId;

        public static BlockResponse from(Block b) {
            BlockResponse r = new BlockResponse();
            r.id = b.getId();
            r.name = b.getName();
            r.totalFloors = b.getTotalFloors();
            r.apartmentId = b.getApartment().getId();
            return r;
        }
    }

    public static class FlatResponse {
        public Long id;
        public String flatNumber;
        public int floor;
        public FlatType flatType;
        public boolean occupied;
        public Long blockId;
        public String blockName;

        public static FlatResponse from(Flat f) {
            FlatResponse r = new FlatResponse();
            r.id = f.getId();
            r.flatNumber = f.getFlatNumber();
            r.floor = f.getFloor();
            r.flatType = f.getFlatType();
            r.occupied = f.isOccupied();
            r.blockId = f.getBlock().getId();
            r.blockName = f.getBlock().getName();
            return r;
        }
    }

    public static class ParkingSlotResponse {
        public Long id;
        public String slotNumber;
        public boolean occupied;
        public Long flatId;
        public String flatNumber;

        public static ParkingSlotResponse from(ParkingSlot p) {
            ParkingSlotResponse r = new ParkingSlotResponse();
            r.id = p.getId();
            r.slotNumber = p.getSlotNumber();
            r.occupied = p.isOccupied();
            r.flatId = p.getFlat().getId();
            r.flatNumber = p.getFlat().getFlatNumber();
            return r;
        }
    }

    public static class AssignExistingResidentRequest {
        @NotBlank @Email private String email;
        @NotNull private Long flatId;
        private String ownershipType;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public Long getFlatId() { return flatId; }
        public void setFlatId(Long flatId) { this.flatId = flatId; }
        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }
    }

    public static class ClaimFlatRequest {
        @NotNull private Long flatId;
        private String ownershipType;

        public Long getFlatId() { return flatId; }
        public void setFlatId(Long flatId) { this.flatId = flatId; }
        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }
    }

    public static class UnassignedUserResponse {
        public Long userId;
        public String fullName;
        public String email;
        public AuthProvider authProvider;

        public static UnassignedUserResponse from(User user) {
            UnassignedUserResponse r = new UnassignedUserResponse();
            r.userId = user.getId();
            r.fullName = user.getFullName();
            r.email = user.getEmail();
            r.authProvider = user.getAuthProvider();
            return r;
        }
    }

    public static class UpdateResidentRequest {
        private String email;
        private String password;
        private String fullName;
        private String phone;
        private Long flatId;
        private LocalDate moveInDate;
        private String ownershipType;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getFlatId() { return flatId; }
        public void setFlatId(Long flatId) { this.flatId = flatId; }
        public LocalDate getMoveInDate() { return moveInDate; }
        public void setMoveInDate(LocalDate moveInDate) { this.moveInDate = moveInDate; }
        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }
    }

    public static class CreateResidentRequest {
        @NotBlank @jakarta.validation.constraints.Email private String email;
        @NotBlank @Size(min = 8) private String password;
        @NotBlank private String fullName;
        private String phone;
        @NotNull private Long flatId;
        private LocalDate moveInDate;
        private String ownershipType;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getFlatId() { return flatId; }
        public void setFlatId(Long flatId) { this.flatId = flatId; }
        public LocalDate getMoveInDate() { return moveInDate; }
        public void setMoveInDate(LocalDate moveInDate) { this.moveInDate = moveInDate; }
        public String getOwnershipType() { return ownershipType; }
        public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }
    }

    public static class ResidentResponse {
        public Long id;
        public Long userId;
        public String fullName;
        public String email;
        public String phone;
        public Long flatId;
        public String flatNumber;
        public String blockName;
        public LocalDate moveInDate;
        public String ownershipType;
        public String parkingSlot;

        public static ResidentResponse from(Resident resident, ParkingSlot parking) {
            ResidentResponse r = new ResidentResponse();
            r.id = resident.getId();
            r.userId = resident.getUser().getId();
            r.fullName = resident.getUser().getFullName();
            r.email = resident.getUser().getEmail();
            r.phone = resident.getUser().getPhone();
            r.flatId = resident.getFlat().getId();
            r.flatNumber = resident.getFlat().getFlatNumber();
            r.blockName = resident.getFlat().getBlock().getName();
            r.moveInDate = resident.getMoveInDate();
            r.ownershipType = resident.getOwnershipType();
            r.parkingSlot = parking != null ? parking.getSlotNumber() : null;
            return r;
        }
    }

    public static class CreateStaffRequest {
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 8) private String password;
        @NotBlank private String fullName;
        private String phone;
        @NotBlank private String department;
        @NotBlank private String designation;
        private LocalDate joinDate;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getDesignation() { return designation; }
        public void setDesignation(String designation) { this.designation = designation; }
        public LocalDate getJoinDate() { return joinDate; }
        public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    }

    public static class StaffResponse {
        public Long id;
        public Long userId;
        public String fullName;
        public String email;
        public String phone;
        public String department;
        public String designation;
        public LocalDate joinDate;
        public boolean active;
        public boolean gateSecurity;

        public static StaffResponse from(Staff staff) {
            StaffResponse r = new StaffResponse();
            r.id = staff.getId();
            r.userId = staff.getUser().getId();
            r.fullName = staff.getUser().getFullName();
            r.email = staff.getUser().getEmail();
            r.phone = staff.getUser().getPhone();
            r.department = staff.getDepartment();
            r.designation = staff.getDesignation();
            r.joinDate = staff.getJoinDate();
            r.active = staff.getUser().isActive();
            r.gateSecurity = isGateSecurity(staff.getDepartment(), staff.getDesignation());
            return r;
        }
    }

    public static boolean isGateSecurity(String department, String designation) {
        String dept = department == null ? "" : department.toLowerCase();
        String des = designation == null ? "" : designation.toLowerCase();
        return dept.contains("security") || des.contains("gate");
    }

    public static class CreateServiceRequest {
        @NotBlank private String title;
        @NotBlank private String description;
        @NotNull private ServiceCategory category;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public ServiceCategory getCategory() { return category; }
        public void setCategory(ServiceCategory category) { this.category = category; }
    }

    public static class AssignServiceRequest {
        @NotNull private Long staffId;
        public Long getStaffId() { return staffId; }
        public void setStaffId(Long staffId) { this.staffId = staffId; }
    }

    public static class UpdateServiceStatusRequest {
        @NotNull private ServiceRequestStatus status;
        public ServiceRequestStatus getStatus() { return status; }
        public void setStatus(ServiceRequestStatus status) { this.status = status; }
    }

    public static class ServiceRequestResponse {
        public Long id;
        public String title;
        public String description;
        public ServiceCategory category;
        public ServiceRequestStatus status;
        public Long residentId;
        public String residentName;
        public String flatNumber;
        public Long assignedStaffId;
        public String assignedStaffName;
        public Instant createdAt;
        public Instant updatedAt;

        public static ServiceRequestResponse from(ServiceRequest sr) {
            ServiceRequestResponse r = new ServiceRequestResponse();
            r.id = sr.getId();
            r.title = sr.getTitle();
            r.description = sr.getDescription();
            r.category = sr.getCategory();
            r.status = sr.getStatus();
            r.residentId = sr.getResident().getId();
            r.residentName = sr.getResident().getUser().getFullName();
            r.flatNumber = sr.getResident().getFlat().getFlatNumber();
            if (sr.getAssignedStaff() != null) {
                r.assignedStaffId = sr.getAssignedStaff().getId();
                r.assignedStaffName = sr.getAssignedStaff().getUser().getFullName();
            }
            r.createdAt = sr.getCreatedAt();
            r.updatedAt = sr.getUpdatedAt();
            return r;
        }
    }

    public static class NoticeRequest {
        @NotBlank private String title;
        @NotBlank private String content;
        @NotNull private NoticeVisibility visibility;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public NoticeVisibility getVisibility() { return visibility; }
        public void setVisibility(NoticeVisibility visibility) { this.visibility = visibility; }
    }

    public static class NoticeResponse {
        public Long id;
        public String title;
        public String content;
        public NoticeVisibility visibility;
        public String createdByName;
        public Instant createdAt;
        public Instant updatedAt;

        public static NoticeResponse from(Notice n) {
            return from(n, true);
        }

        public static NoticeResponse fromAudience(Notice n) {
            return from(n, false);
        }

        private static NoticeResponse from(Notice n, boolean includeVisibility) {
            NoticeResponse r = new NoticeResponse();
            r.id = n.getId();
            r.title = n.getTitle();
            r.content = n.getContent();
            r.visibility = includeVisibility ? n.getVisibility() : null;
            r.createdByName = n.getCreatedBy().getFullName();
            r.createdAt = n.getCreatedAt();
            r.updatedAt = n.getUpdatedAt();
            return r;
        }
    }

    public static class CreateVisitorRequest {
        @NotBlank private String visitorName;
        private String visitorPhone;
        private String purpose;
        @NotNull private Long residentId;

        public String getVisitorName() { return visitorName; }
        public void setVisitorName(String visitorName) { this.visitorName = visitorName; }
        public String getVisitorPhone() { return visitorPhone; }
        public void setVisitorPhone(String visitorPhone) { this.visitorPhone = visitorPhone; }
        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }
        public Long getResidentId() { return residentId; }
        public void setResidentId(Long residentId) { this.residentId = residentId; }
    }

    public static class VisitorDecisionRequest {
        @NotNull private VisitorRequestStatus decision;

        public VisitorRequestStatus getDecision() { return decision; }
        public void setDecision(VisitorRequestStatus decision) { this.decision = decision; }
    }

    public static class VisitorRequestResponse {
        public Long id;
        public String visitorName;
        public String visitorPhone;
        public String purpose;
        public VisitorRequestStatus status;
        public Long residentId;
        public String residentName;
        public String flatNumber;
        public String createdByStaffName;
        public Instant createdAt;
        public Instant decidedAt;

        public static VisitorRequestResponse from(VisitorRequest v) {
            VisitorRequestResponse r = new VisitorRequestResponse();
            r.id = v.getId();
            r.visitorName = v.getVisitorName();
            r.visitorPhone = v.getVisitorPhone();
            r.purpose = v.getPurpose();
            r.status = v.getStatus();
            r.residentId = v.getResident().getId();
            r.residentName = v.getResident().getUser().getFullName();
            r.flatNumber = v.getResident().getFlat().getFlatNumber();
            r.createdByStaffName = v.getCreatedByStaff().getUser().getFullName();
            r.createdAt = v.getCreatedAt();
            r.decidedAt = v.getDecidedAt();
            return r;
        }
    }

    public static class DashboardStats {
        public long totalFlats;
        public long occupiedFlats;
        public long totalResidents;
        public long totalStaff;
        public long openServiceRequests;
        public long pendingVisitors;
    }
}
