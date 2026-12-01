package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.EstadoInforme;
import java.time.LocalDateTime;

public record InformeResponse(
    Long id,
    Long asignacionId,
    Long intentoId,
    String estudiante,
    String docente,
    String asignatura,
    String objetivo,
    Integer respuestasCorrectas,
    Integer respuestasIncorrectas,
    Double rendimiento,
    String fortalezas,
    String contenidosPorReforzar,
    String observacionDocente,
    EstadoInforme estado,
    LocalDateTime fechaGeneracion,
    LocalDateTime fechaValidacion
) {}
