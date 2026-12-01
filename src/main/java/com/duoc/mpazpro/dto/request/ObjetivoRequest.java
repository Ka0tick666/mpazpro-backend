package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record ObjetivoRequest(

    @NotNull
    Long unidadId,

    @NotBlank
    @Size(max = 50)
    String codigo,

    @NotBlank
    @Size(max = 200)
    String titulo,

    @NotBlank
    String descripcion,

    String eje,

    String referenciaCurricular,

    String versionCurricular,

    Boolean activo

) {}
