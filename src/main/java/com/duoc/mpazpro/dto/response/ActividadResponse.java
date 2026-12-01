package com.duoc.mpazpro.dto.response;

import com.duoc.mpazpro.model.enums.*;
import java.util.List;

public record ActividadResponse(
    Long id,
    Long objetivoId,
    String titulo,
    String instrucciones,
    TipoActividad tipo,
    Integer dificultad,
    Integer orden,
    EstadoMaterial estado,
    List<PreguntaResponse> preguntas
) {}
