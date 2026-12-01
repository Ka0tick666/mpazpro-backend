package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.EstadoMaterial;

public record UnidadResponse(
    Long id,
    Long asignaturaId,
    String titulo,
    String descripcion,
    Integer orden,
    EstadoMaterial estado
) {}
