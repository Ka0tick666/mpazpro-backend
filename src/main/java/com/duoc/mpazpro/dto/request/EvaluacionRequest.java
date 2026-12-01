package com.duoc.mpazpro.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record EvaluacionRequest(

    @NotNull
    Long objetivoId,

    @NotBlank
    @Size(max = 200)
    String titulo,

    String instrucciones,

    @NotNull
    @Min(1)
    @Max(10)
    Integer maxIntentos,

    @NotEmpty
    @Size(max = 30)
    List<@NotNull @Valid PreguntaRequest> preguntas

) {}
