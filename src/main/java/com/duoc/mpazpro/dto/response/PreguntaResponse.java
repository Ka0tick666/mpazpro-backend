package com.duoc.mpazpro.dto.response;

import java.util.List;

public record PreguntaResponse(
    Long id,
    String enunciado,
    String imagenUrl,
    String audioUrl,
    String explicacion,
    Integer puntaje,
    Integer orden,
    List<AlternativaResponse> alternativas
) {}
