package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record UnidadCompletaRequest(

    @NotNull Long asignaturaId,
    @NotBlank @Size(max = 150) String titulo,
    @Size(max = 1000) String descripcion,
    @NotNull @Min(1) Integer orden,

    @NotBlank @Size(max = 50) String codigoObjetivo,
    @NotBlank @Size(max = 200) String tituloObjetivo,
    @NotBlank String descripcionObjetivo,

    @NotBlank @Size(max = 200) String tituloMaterial,
    @NotBlank String contenido,
    @Size(max = 500) String imagenUrl,
    @Size(max = 500) String audioUrl,
    String ejemploGuiado,
    String instrucciones,
    @Size(max = 500) String origenRecurso,

    @NotNull Long estudianteId,
    @NotNull @Min(1) @Max(10) Integer maxIntentos

) {}