package com.duoc.mpazpro.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record EntregaActividadRequest(

    @NotEmpty
    List<@NotNull @Valid RespuestaPreguntaRequest> respuestas

) {}
