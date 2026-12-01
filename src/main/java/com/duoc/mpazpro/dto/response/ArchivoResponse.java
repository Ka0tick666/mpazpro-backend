package com.duoc.mpazpro.dto.response;

public record ArchivoResponse(
    String nombreOriginal,
    String nombreArchivo,
    String url,
    String tipo,
    Long tamano
) {}
