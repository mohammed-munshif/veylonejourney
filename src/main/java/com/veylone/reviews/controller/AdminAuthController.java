package com.veylone.reviews.controller;

import com.veylone.reviews.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// CORS is handled globally by CorsConfig — no per-controller @CrossOrigin needed.
@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Value("${admin.password}")
    private String adminPassword;

    // POST /api/admin/login — checks the password against the real backend
    // secret. On success the frontend reuses this same password as the
    // X-Admin-Key header for all subsequent admin requests.
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Void>> login(@RequestBody Map<String, String> body) {
        String password = body.getOrDefault("password", "");
        if (adminPassword.equals(password)) {
            return ResponseEntity.ok(ApiResponse.ok("Login successful", null));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Incorrect password"));
    }
}
