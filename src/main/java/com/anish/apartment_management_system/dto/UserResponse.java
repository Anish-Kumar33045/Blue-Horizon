package com.anish.apartment_management_system.dto;

import com.anish.apartment_management_system.entity.enums.AuthProvider;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.User;

public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private Role role;
    private AuthProvider authProvider;
    private boolean emailVerified;
    private boolean active;
    private boolean hasResidentProfile;
    private String ownershipType;
    private String department;
    private String designation;
    private boolean gateSecurity;

    public static UserResponse from(User user, boolean hasResidentProfile) {
        UserResponse response = new UserResponse();
        response.id = user.getId();
        response.email = user.getEmail();
        response.fullName = user.getFullName();
        response.phone = user.getPhone();
        response.role = user.getRole();
        response.authProvider = user.getAuthProvider();
        response.emailVerified = user.isEmailVerified();
        response.active = user.isActive();
        response.hasResidentProfile = hasResidentProfile;
        return response;
    }

    public static UserResponse from(User user) {
        return from(user, false);
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public AuthProvider getAuthProvider() { return authProvider; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isActive() { return active; }
    public boolean isHasResidentProfile() { return hasResidentProfile; }
    public String getOwnershipType() { return ownershipType; }
    public void setOwnershipType(String ownershipType) { this.ownershipType = ownershipType; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public boolean isGateSecurity() { return gateSecurity; }
    public void setGateSecurity(boolean gateSecurity) { this.gateSecurity = gateSecurity; }
}
