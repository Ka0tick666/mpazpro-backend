package com.duoc.mpazpro.dto.response;

public record LoginResponse(
    String token,
    String tipo,
    UsuarioResponse usuario
) {}
