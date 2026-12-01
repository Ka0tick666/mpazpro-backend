package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.HistorialRevisionResponse;
import com.duoc.mpazpro.service.HistorialRevisionService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/utp/historial")
@RequiredArgsConstructor
@PreAuthorize("hasRole('UTP')")
@Tag(name = "UTP - Historial de revisiones")
@SecurityRequirement(name = "bearerAuth")
public class UtpHistorialController {

    private final HistorialRevisionService service;

    @GetMapping
    public List<HistorialRevisionResponse> listar() {
        return service.listar();
    }

    @GetMapping("/material/{id}")
    public List<HistorialRevisionResponse> listarPorMaterial(
            @PathVariable Long id
    ) {
        return service.listarPorMaterial(id);
    }
}