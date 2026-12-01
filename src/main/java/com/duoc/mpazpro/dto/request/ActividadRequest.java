package com.duoc.mpazpro.dto.request;

import com.duoc.mpazpro.model.enums.TipoActividad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record ActividadRequest(

    @NotNull
    Long objetivoId,

    @NotBlank
    @Size(max = 200)
    String titulo,

    String instrucciones,

    @NotNull
    TipoActividad tipo,

    @NotNull
    @Min(1)
    @Max(3)
    Integer dificultad,

    @NotNull
    @Min(1)
    Integer orden,

    @NotEmpty
    @Size(max = 30)
    List<@NotNull @Valid PreguntaRequest> preguntas

) {}
