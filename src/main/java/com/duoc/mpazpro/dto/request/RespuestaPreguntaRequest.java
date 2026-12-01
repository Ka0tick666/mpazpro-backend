package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.NotNull;

public record RespuestaPreguntaRequest(

    @NotNull
    Long preguntaId,

    @NotNull
    Long alternativaId

) {}
