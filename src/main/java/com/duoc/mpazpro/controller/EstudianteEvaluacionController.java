package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.EstudianteEvaluacionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/estudiante/asignaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ESTUDIANTE')")
@Tag(name = "Estudiante - Evaluaciones finales")
@SecurityRequirement(name = "bearerAuth")
public class EstudianteEvaluacionController {

    private final EstudianteEvaluacionService service;

    @GetMapping("/{id}/evaluaciones")
    public List<EvaluacionDisponibleResponse> listar(
            @PathVariable Long id,
            Authentication auth
    ) {

        return service.listar(
            id,
            auth.getName()
        );
    }

    @PostMapping("/{id}/evaluaciones/{evaluacionId}/responder")
    public ResultadoEvaluacionResponse responder(
            @PathVariable Long id,
            @PathVariable Long evaluacionId,
            @Valid @RequestBody EntregaActividadRequest request,
            Authentication auth
    ) {

        return service.responder(
            id,
            evaluacionId,
            request,
            auth.getName()
        );
    }

    @GetMapping("/{id}/evaluaciones/{evaluacionId}/intentos")
    public List<IntentoResponse> historial(
            @PathVariable Long id,
            @PathVariable Long evaluacionId,
            Authentication auth
    ) {

        return service.historial(
            id,
            evaluacionId,
            auth.getName()
        );
    }
}
