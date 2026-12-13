package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.UnidadCompletaRequest;
import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.service.UnidadCompletaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/docente/unidades")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
public class DocenteUnidadCompletaController {

    private final UnidadCompletaService service;

    @PostMapping("/completa")
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadResponse crear(
            @Valid @RequestBody UnidadCompletaRequest request,
            Principal principal
    ) {
        return service.crear(
            request,
            principal.getName()
        );
    }
}