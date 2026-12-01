package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.service.ActividadEvaluacionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/utp")
@RequiredArgsConstructor
@PreAuthorize("hasRole('UTP')")
@Tag(name = "UTP - Actividades y evaluaciones")
@SecurityRequirement(name = "bearerAuth")
public class UtpActividadEvaluacionController {

    private final ActividadEvaluacionService service;

    @PostMapping("/actividades")
    @ResponseStatus(HttpStatus.CREATED)
    public ActividadResponse crearActividad(
            @Valid @RequestBody ActividadRequest request
    ) {

        return service.crearActividad(request);
    }

    @GetMapping("/objetivos/{id}/actividades")
    public List<ActividadResponse> listarActividades(
            @PathVariable Long id
    ) {

        return service.listarActividades(id);
    }

    @PatchMapping("/actividades/{id}/estado")
    public ActividadResponse estadoActividad(
            @PathVariable Long id,
            @RequestParam EstadoMaterial estado
    ) {

        return service.cambiarEstadoActividad(id, estado);
    }

    @PostMapping("/evaluaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluacionResponse crearEvaluacion(
            @Valid @RequestBody EvaluacionRequest request
    ) {

        return service.crearEvaluacion(request);
    }

    @GetMapping("/objetivos/{id}/evaluaciones")
    public List<EvaluacionResponse> listarEvaluaciones(
            @PathVariable Long id
    ) {

        return service.listarEvaluaciones(id);
    }

    @PatchMapping("/evaluaciones/{id}/estado")
    public EvaluacionResponse estadoEvaluacion(
            @PathVariable Long id,
            @RequestParam EstadoMaterial estado
    ) {

        return service.cambiarEstadoEvaluacion(id, estado);
    }
}
