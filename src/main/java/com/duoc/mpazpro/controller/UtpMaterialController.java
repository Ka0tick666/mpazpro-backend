package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.MaterialResponse;
import com.duoc.mpazpro.service.MaterialService;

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
@RequestMapping("/api/utp/materiales")
@RequiredArgsConstructor
@PreAuthorize("hasRole('UTP')")
@Tag(name = "UTP - Material educativo")
@SecurityRequirement(name = "bearerAuth")
public class UtpMaterialController {

    private final MaterialService materialService;

    @GetMapping
    public List<MaterialResponse> listar() {

        return materialService.listarTodos();
    }

    @GetMapping("/pendientes")
    public List<MaterialResponse> pendientes() {

        return materialService.listarPendientes();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialResponse crear(
            @Valid @RequestBody MaterialRequest request,
            Authentication auth
    ) {

        return materialService.crear(
            request,
            auth.getName()
        );
    }

    @PutMapping("/{id}")
    public MaterialResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MaterialRequest request,
            Authentication auth
    ) {

        return materialService.actualizar(
            id,
            request,
            auth.getName()
        );
    }

    @PostMapping("/{id}/enviar-revision")
    public MaterialResponse enviarRevision(
            @PathVariable Long id,
            Authentication auth
    ) {

        return materialService.enviarRevision(
            id,
            auth.getName()
        );
    }

    @PatchMapping("/{id}/estado")
    public MaterialResponse revisar(
            @PathVariable Long id,
            @Valid @RequestBody RevisionMaterialRequest request,
            Authentication auth
    ) {

        return materialService.revisar(
            id,
            request,
            auth.getName()
        );
    }
}
