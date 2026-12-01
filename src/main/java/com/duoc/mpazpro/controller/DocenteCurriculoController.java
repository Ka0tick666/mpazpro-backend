package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.DocenteCurriculoService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/docente")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Docente - Curriculo")
@SecurityRequirement(name = "bearerAuth")
public class DocenteCurriculoController {

    private final DocenteCurriculoService service;

    @GetMapping("/asignaturas")
    public List<AsignaturaResponse> asignaturas() {

        return service.asignaturas();
    }

    @GetMapping("/asignaturas/{id}/unidades")
    public List<UnidadResponse> unidades(
            @PathVariable Long id
    ) {

        return service.unidades(id);
    }

    @GetMapping("/unidades/{id}/objetivos")
    public List<ObjetivoResponse> objetivos(
            @PathVariable Long id
    ) {

        return service.objetivos(id);
    }

    @GetMapping("/objetivos/{id}/materiales")
    public List<MaterialResponse> materiales(
            @PathVariable Long id
    ) {

        return service.materiales(id);
    }
}
