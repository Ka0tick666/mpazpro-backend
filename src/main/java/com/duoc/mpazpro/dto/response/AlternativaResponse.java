package com.duoc.mpazpro.dto.response;

public record AlternativaResponse(
    Long id,
    String texto,
    String imagenUrl,
    Boolean correcta,
    Integer orden
) {}
