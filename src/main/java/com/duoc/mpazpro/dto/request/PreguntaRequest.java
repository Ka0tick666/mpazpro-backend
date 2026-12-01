package com.duoc.mpazpro.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record PreguntaRequest(

    @NotBlank
    String enunciado,

    @Size(max = 500)
    String imagenUrl,

    @Size(max = 500)
    String audioUrl,

    String explicacion,

    @NotNull
    @Min(1)
    @Max(100)
    Integer puntaje,

    @NotNull
    @Size(min = 2, max = 4)
    List<@NotNull @Valid AlternativaRequest> alternativas

) {}
