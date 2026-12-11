package com.anish.apartment_management_system.controller;

import com.anish.apartment_management_system.dto.*;
import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.security.UserPrincipal;
import com.anish.apartment_management_system.service.ApartmentService;
import com.anish.apartment_management_system.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final ApartmentService apartmentService;

    public AuthController(AuthService authService, ApartmentService apartmentService) {
        this.authService = authService;
        this.apartmentService = apartmentService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiMessage> logout() {
        // JWT is stateless; client discards the token
        return ResponseEntity.ok(new ApiMessage("Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(authService.me(principal));
    }

    @GetMapping("/vacant-flats")
    public ResponseEntity<List<FlatResponse>> vacantFlats() {
        return ResponseEntity.ok(apartmentService.listFlats(null, false, null));
    }

    @GetMapping("/oauth2/providers")
    public ResponseEntity<Map<String, String>> oauthProviders() {
        return ResponseEntity.ok(Map.of(
                "google", "/oauth2/authorization/google",
                "github", "/oauth2/authorization/github"
        ));
    }
}
