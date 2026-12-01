package com.duoc.mpazpro.dto.response;

public record EvaluacionDisponibleResponse(
    EvaluacionResponse evaluacion,
    Boolean desbloqueada,
    Integer intentosUtilizados,
    Integer intentosPermitidos,
    Integer intentosRestantes,
    Boolean completada
) {}
