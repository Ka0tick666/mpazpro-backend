package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.service.AprobacionUnidadService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/utp/unidades")
@RequiredArgsConstructor
@PreAuthorize("hasRole('UTP')")
public class UtpAprobacionUnidadController {

    private final AprobacionUnidadService service;

    @PatchMapping("/{id}/aprobar")
    public UnidadResponse aprobar(
            @PathVariable Long id,
            Principal principal
    ) {
        return service.aprobar(id, principal.getName());
    }
}