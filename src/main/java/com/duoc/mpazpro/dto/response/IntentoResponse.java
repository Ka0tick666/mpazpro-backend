package com.duoc.mpazpro.dto.response;

import java.time.LocalDateTime;

public record IntentoResponse(
    Long id,
    Long evaluacionId,
    Integer numeroIntento,
    Integer puntajeObtenido,
    Integer puntajeTotal,
    Boolean finalizado,
    LocalDateTime fechaFinalizacion
) {}
