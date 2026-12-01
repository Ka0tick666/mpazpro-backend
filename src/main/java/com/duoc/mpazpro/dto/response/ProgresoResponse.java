package com.duoc.mpazpro.dto.response;

import java.time.LocalDateTime;

public record ProgresoResponse(
    Long asignacionId,
    Integer materialesRevisados,
    Integer totalMateriales,
    Integer actividadesCompletadas,
    Integer totalActividades,
    Integer desafiosCompletados,
    Integer totalDesafios,
    Boolean evaluacionCompletada,
    Integer totalEvaluaciones,
    Double porcentaje,
    LocalDateTime ultimaActualizacion
) {}
