package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import java.util.List;

public record EvaluacionResponse(
    Long id,
    Long objetivoId,
    String titulo,
    String instrucciones,
    Integer maxIntentos,
    EstadoMaterial estado,
    List<PreguntaResponse> preguntas
) {}
