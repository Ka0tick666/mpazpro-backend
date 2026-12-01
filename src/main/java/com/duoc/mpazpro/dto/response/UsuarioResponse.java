package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.Rol;

public record UsuarioResponse(
    Long id,
    String nombre,
    String apellido,
    String correo,
    Rol rol,
    Boolean activo
) {}
