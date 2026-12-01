package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import java.time.LocalDateTime;

public record MaterialResponse(
    Long id,
    Long objetivoId,
    Long autorId,
    String autor,
    String titulo,
    String contenido,
    String imagenUrl,
    String audioUrl,
    String ejemploGuiado,
    String instrucciones,
    String origenRecurso,
    Integer orden,
    EstadoMaterial estado,
    String observacionRevision,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaRevision,
    LocalDateTime fechaPublicacion
) {}
