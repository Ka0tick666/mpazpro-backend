package com.duoc.mpazpro.dto.response;

public record ObjetivoResponse(
    Long id,
    Long unidadId,
    String codigo,
    String titulo,
    String descripcion,
    String eje,
    String referenciaCurricular,
    String versionCurricular,
    Boolean activo
) {}
