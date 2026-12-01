package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.AsignacionRequest;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.AsignacionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/docente")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Docente - Asignaciones")
@SecurityRequirement(name = "bearerAuth")
public class DocenteAsignacionController {

    private final AsignacionService asignacionService;

    @GetMapping("/estudiantes")
    public List<UsuarioResponse> estudiantes() {

        return asignacionService.listarEstudiantes();
    }

    @GetMapping("/asignaciones")
    public List<AsignacionResponse> listar(
            Authentication auth
    ) {

        return asignacionService.listarDocente(
            auth.getName()
        );
    }

    @PostMapping("/asignaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public AsignacionResponse crear(
            @Valid @RequestBody AsignacionRequest request,
            Authentication auth
    ) {

        return asignacionService.crear(
            request,
            auth.getName()
        );
    }

    @DeleteMapping("/asignaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(
            @PathVariable Long id,
            Authentication auth
    ) {

        asignacionService.desactivar(
            id,
            auth.getName()
        );
    }
}
