package com.duoc.mpazpro.dto.response;

import java.util.List;

public record ResultadoEvaluacionResponse(
    Long intentoId,
    Long evaluacionId,
    Integer numeroIntento,
    Integer intentosRestantes,
    Integer respuestasCorrectas,
    Integer respuestasIncorrectas,
    Integer puntajeObtenido,
    Integer puntajeTotal,
    Double rendimiento,
    List<CorreccionPreguntaResponse> correcciones,
    ProgresoResponse progreso
) {}
