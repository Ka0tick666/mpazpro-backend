package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.LoginRequest;
import com.duoc.mpazpro.dto.response.LoginResponse;
import com.duoc.mpazpro.dto.response.UsuarioResponse;
import com.duoc.mpazpro.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
            authService.login(request)
        );
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil autenticado")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioResponse> me(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
            authService.obtenerPerfil(
                authentication.getName()
            )
        );
    }
}
