package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.dto.AuthResponse;
import com.cibertec.nikkei.dto.LoginRequest;
import com.cibertec.nikkei.dto.RegisterRequest;
import com.cibertec.nikkei.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> iniciarSesion(@Valid @RequestBody LoginRequest payload) {
        return ResponseEntity.ok(authService.login(payload));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrarCuenta(@Valid @RequestBody RegisterRequest payload) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(payload));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> perfilActual(Authentication auth) {
        return ResponseEntity.ok(authService.getCurrentUser(auth.getName()));
    }
}
