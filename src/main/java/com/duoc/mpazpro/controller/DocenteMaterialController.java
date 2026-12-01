package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.request.MaterialRequest;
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
@RequestMapping("/api/docente/materiales")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCENTE')")
@Tag(name = "Docente - Material educativo")
@SecurityRequirement(name = "bearerAuth")
public class DocenteMaterialController {

    private final MaterialService materialService;

    @GetMapping
    public List<MaterialResponse> listar(
            Authentication auth
    ) {

        return materialService.listarPropios(auth.getName());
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
}
