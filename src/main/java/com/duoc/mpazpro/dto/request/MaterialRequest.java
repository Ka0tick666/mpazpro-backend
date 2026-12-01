package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record MaterialRequest(

    @NotNull
    Long objetivoId,

    @NotBlank
    @Size(max = 200)
    String titulo,

    String contenido,

    @Size(max = 500)
    String imagenUrl,

    @Size(max = 500)
    String audioUrl,

    String ejemploGuiado,

    String instrucciones,

    @Size(max = 500)
    String origenRecurso,

    @NotNull
    @Min(1)
    Integer orden

) {}
