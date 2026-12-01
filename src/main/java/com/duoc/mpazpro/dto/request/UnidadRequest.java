package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record UnidadRequest(

    @NotNull
    Long asignaturaId,

    @NotBlank
    @Size(max = 150)
    String titulo,

    @Size(max = 1000)
    String descripcion,

    @NotNull
    @Min(1)
    Integer orden

) {}
