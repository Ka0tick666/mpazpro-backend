package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.CurriculoService;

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
@Tag(name = "UTP - Gestion curricular")
@SecurityRequirement(name = "bearerAuth")
public class UtpCurriculoController {

    private final CurriculoService curriculoService;

    // ASIGNATURAS

    @GetMapping("/asignaturas")
    public List<AsignaturaResponse> listarAsignaturas() {

        return curriculoService.listarAsignaturas();
    }

    @PostMapping("/asignaturas")
    @ResponseStatus(HttpStatus.CREATED)
    public AsignaturaResponse crearAsignatura(
            @Valid @RequestBody AsignaturaRequest request
    ) {

        return curriculoService.crearAsignatura(request);
    }

    @PutMapping("/asignaturas/{id}")
    public AsignaturaResponse actualizarAsignatura(
            @PathVariable Long id,
            @Valid @RequestBody AsignaturaRequest request
    ) {

        return curriculoService.actualizarAsignatura(
            id, request
        );
    }

    // UNIDADES

    @GetMapping("/asignaturas/{id}/unidades")
    public List<UnidadResponse> listarUnidades(
            @PathVariable Long id
    ) {

        return curriculoService.listarUnidades(id);
    }

    @PostMapping("/unidades")
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadResponse crearUnidad(
            @Valid @RequestBody UnidadRequest request
    ) {

        return curriculoService.crearUnidad(request);
    }

    @PutMapping("/unidades/{id}")
    public UnidadResponse actualizarUnidad(
            @PathVariable Long id,
            @Valid @RequestBody UnidadRequest request
    ) {

        return curriculoService.actualizarUnidad(id, request);
    }

    // OBJETIVOS DE APRENDIZAJE

    @GetMapping("/unidades/{id}/objetivos")
    public List<ObjetivoResponse> listarObjetivos(
            @PathVariable Long id
    ) {

        return curriculoService.listarObjetivos(id);
    }

    @PostMapping("/objetivos")
    @ResponseStatus(HttpStatus.CREATED)
    public ObjetivoResponse crearObjetivo(
            @Valid @RequestBody ObjetivoRequest request
    ) {

        return curriculoService.crearObjetivo(request);
    }

    @PutMapping("/objetivos/{id}")
    public ObjetivoResponse actualizarObjetivo(
            @PathVariable Long id,
            @Valid @RequestBody ObjetivoRequest request
    ) {

        return curriculoService.actualizarObjetivo(
            id, request
        );
    }
}
