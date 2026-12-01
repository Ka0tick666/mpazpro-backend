package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record AsignacionRequest(

    @NotNull
    Long estudianteId,

    @NotNull
    Long objetivoId,

    LocalDateTime disponibleDesde,

    LocalDateTime disponibleHasta,

    @NotNull
    @Min(1)
    @Max(10)
    Integer maxIntentos

) {}
