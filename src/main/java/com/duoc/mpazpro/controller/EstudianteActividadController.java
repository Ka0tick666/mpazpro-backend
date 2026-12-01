package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.*;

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
@Tag(name = "Estudiante - Actividades y progreso")
@SecurityRequirement(name = "bearerAuth")
public class EstudianteActividadController {

    private final EstudianteActividadService actividadService;
    private final ProgresoService progresoService;

    @GetMapping("/{id}/actividades")
    public List<ActividadResponse> actividades(
            @PathVariable Long id,
            Authentication auth
    ) {

        return actividadService.listar(
            id,
            auth.getName()
        );
    }

    @PostMapping("/{id}/actividades/{actividadId}/responder")
    public ResultadoActividadResponse responder(
            @PathVariable Long id,
            @PathVariable Long actividadId,
            @Valid @RequestBody EntregaActividadRequest request,
            Authentication auth
    ) {

        return actividadService.responder(
            id,
            actividadId,
            request,
            auth.getName()
        );
    }

    @GetMapping("/{id}/progreso")
    public ProgresoResponse progreso(
            @PathVariable Long id,
            Authentication auth
    ) {

        return progresoService.consultar(
            id,
            auth.getName()
        );
    }

    @PostMapping("/{id}/materiales/{materialId}/completar")
    public ProgresoResponse completarMaterial(
            @PathVariable Long id,
            @PathVariable Long materialId,
            Authentication auth
    ) {

        return progresoService.completarMaterial(
            id,
            materialId,
            auth.getName()
        );
    }
}
