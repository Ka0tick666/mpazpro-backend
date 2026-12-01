package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.model.enums.Rol;
import java.time.LocalDateTime;

public record HistorialRevisionResponse(
    Long id,
    Long materialId,
    String material,
    Long usuarioId,
    String usuario,
    Rol rol,
    EstadoMaterial estadoAnterior,
    EstadoMaterial estadoNuevo,
    String observacion,
    LocalDateTime fecha
) {}