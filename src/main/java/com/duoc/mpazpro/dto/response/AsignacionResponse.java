package com.duoc.mpazpro.dto.response;

import java.time.LocalDateTime;

public record AsignacionResponse(
    Long id,
    Long docenteId,
    String docente,
    Long estudianteId,
    String estudiante,
    Long objetivoId,
    String objetivo,
    Long asignaturaId,
    String asignatura,
    Long unidadId,
    String unidad,
    LocalDateTime fechaAsignacion,
    LocalDateTime disponibleDesde,
    LocalDateTime disponibleHasta,
    Integer maxIntentos,
    Double progreso,
    Boolean activa
) {}
