package com.duoc.mpazpro.dto.response;

public record CorreccionPreguntaResponse(
    Long preguntaId,
    Long alternativaSeleccionadaId,
    Long alternativaCorrectaId,
    Boolean correcta,
    String explicacion,
    Integer puntaje
) {}
