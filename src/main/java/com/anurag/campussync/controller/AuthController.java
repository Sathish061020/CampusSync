package com.anurag.campussync.controller;
 
import com.anurag.campussync.dto.request.LoginRequest;
import com.anurag.campussync.dto.request.RegisterRequest;
import com.anurag.campussync.dto.response.ApiResponse;
import com.anurag.campussync.dto.response.AuthResponse;
import com.anurag.campussync.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 
@RestController
@RequestMapping("/auth")
public class AuthController {
 
    private final AuthService authService;
 
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
 
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(
            ApiResponse.success("Login successful", authService.login(request)));
    }
 
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            @Valid @RequestBody RegisterRequest request) {
        authService.registerStudent(request);
        return ResponseEntity.ok(
            ApiResponse.success("Registration successful. Await admin approval.", null));
    }
 
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestParam String token) {
        return ResponseEntity.ok(
            ApiResponse.success("Token refreshed", authService.refreshToken(token)));
    }
}