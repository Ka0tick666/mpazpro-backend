package com.duoc.mpazpro.dto.response;

import java.util.List;

public record ResultadoActividadResponse(
    Long actividadId,
    Integer respuestasCorrectas,
    Integer respuestasIncorrectas,
    Integer puntajeObtenido,
    Integer puntajeTotal,
    Boolean completada,
    List<CorreccionPreguntaResponse> correcciones,
    ProgresoResponse progreso
) {}
