package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.service.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/estudiante")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ESTUDIANTE')")
@Tag(name = "Estudiante - Contenido educativo")
@SecurityRequirement(name = "bearerAuth")
public class EstudianteContenidoController {

    private final AsignacionService asignacionService;
    private final EstudianteContenidoService contenidoService;

    @GetMapping("/asignaciones")
    public List<AsignacionResponse> asignaciones(
            Authentication auth
    ) {

        return asignacionService.listarEstudiante(
            auth.getName()
        );
    }

    @GetMapping("/asignaciones/{id}/materiales")
    public List<MaterialResponse> materiales(
            @PathVariable Long id,
            Authentication auth
    ) {

        return contenidoService.listarMateriales(
            id,
            auth.getName()
        );
    }
}
