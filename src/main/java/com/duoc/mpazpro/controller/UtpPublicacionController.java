package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.service.PublicacionService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/utp/unidades")
@RequiredArgsConstructor
@PreAuthorize("hasRole('UTP')")
@Tag(name = "UTP - Publicaciones")
@SecurityRequirement(name = "bearerAuth")
public class UtpPublicacionController {

    private final PublicacionService publicacionService;

    @PatchMapping("/{id}/estado")
    public UnidadResponse cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoMaterial estado
    ) {

        return publicacionService.cambiarEstado(
            id,
            estado
        );
    }
}
