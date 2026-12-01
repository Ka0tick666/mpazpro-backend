package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.ValidarInformeRequest;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.InformeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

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
@Tag(name = "Docente - Informes pedagogicos")
@SecurityRequirement(name = "bearerAuth")
public class DocenteInformeController {

    private final InformeService informeService;

    @GetMapping("/asignaciones/{id}/progreso")
    public ProgresoResponse progreso(
            @PathVariable Long id,
            Authentication auth
    ) {

        return informeService.progreso(
            id,
            auth.getName()
        );
    }

    @GetMapping("/asignaciones/{id}/intentos")
    public List<IntentoResponse> intentos(
            @PathVariable Long id,
            Authentication auth
    ) {

        return informeService.intentos(
            id,
            auth.getName()
        );
    }

    @PostMapping("/intentos/{id}/informe")
    public InformeResponse generar(
            @PathVariable Long id,
            Authentication auth
    ) {

        return informeService.generar(
            id,
            auth.getName()
        );
    }

    @GetMapping("/asignaciones/{id}/informes")
    public List<InformeResponse> listar(
            @PathVariable Long id,
            Authentication auth
    ) {

        return informeService.listar(
            id,
            auth.getName()
        );
    }

    @GetMapping("/informes/{id}")
    public InformeResponse obtener(
            @PathVariable Long id,
            Authentication auth
    ) {

        return informeService.obtener(
            id,
            auth.getName()
        );
    }

    @PatchMapping("/informes/{id}/validar")
    public InformeResponse validar(
            @PathVariable Long id,
            @Valid @RequestBody ValidarInformeRequest request,
            Authentication auth
    ) {

        return informeService.validar(
            id,
            request.observacion(),
            auth.getName()
        );
    }
}
