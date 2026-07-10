package com.tienda.inventario.controller;

import com.tienda.inventario.dto.LoginRequest;
import com.tienda.inventario.dto.LoginResponse;
import com.tienda.inventario.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (request.getNombreUsuario() == null || request.getNombreUsuario().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Completar los campos vacíos"));
        }

        try {
            LoginResponse response =
                    authService.login(request.getNombreUsuario(), request.getPassword());

            return ResponseEntity.ok(response);

        } catch (RuntimeException ex) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}