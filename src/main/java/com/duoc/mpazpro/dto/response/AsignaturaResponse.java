package com.duoc.mpazpro.dto.response;

public record AsignaturaResponse(
    Long id,
    String nombre,
    String descripcion,
    String nivel,
    String color,
    String icono,
    Boolean activa
) {}
