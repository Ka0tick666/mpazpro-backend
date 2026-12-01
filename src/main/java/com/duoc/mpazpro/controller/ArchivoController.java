package com.duoc.mpazpro.controller;

import com.duoc.mpazpro.dto.response.ArchivoResponse;
import com.duoc.mpazpro.service.ArchivoService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/archivos")
@RequiredArgsConstructor
@Tag(name = "Archivos educativos")
@SecurityRequirement(name = "bearerAuth")
public class ArchivoController {

    private final ArchivoService archivoService;

    @PostMapping(
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAnyRole('DOCENTE', 'UTP')")
    @ResponseStatus(HttpStatus.CREATED)
    public ArchivoResponse cargar(
            @RequestParam("archivo") MultipartFile archivo,
            Authentication auth
    ) {

        return archivoService.guardar(
            archivo,
            auth.getName()
        );
    }

    @GetMapping("/{nombreArchivo}")
    public ResponseEntity<Resource> descargar(
            @PathVariable String nombreArchivo,
            Authentication auth
    ) {

        ArchivoService.Descarga descarga =
            archivoService.obtener(
                nombreArchivo,
                auth.getName()
            );

        String disposition = ContentDisposition
            .attachment()
            .filename(
                descarga.nombreOriginal(),
                StandardCharsets.UTF_8
            )
            .build()
            .toString();

        return ResponseEntity.ok()
            .contentType(
                MediaType.parseMediaType(descarga.tipo())
            )
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                disposition
            )
            .header(
                "X-Content-Type-Options",
                "nosniff"
            )
            .body(descarga.recurso());
    }
}
