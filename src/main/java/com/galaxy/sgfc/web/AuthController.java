package com.galaxy.sgfc.web;

import com.galaxy.sgfc.domain.usuarios.Usuario;
import com.galaxy.sgfc.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }

    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {

        // --- 2. PASA el request AL SERVICIO ---
        Usuario usuario = authService.login(loginRequest, request);

        return ResponseEntity.ok(usuario);
    }
}