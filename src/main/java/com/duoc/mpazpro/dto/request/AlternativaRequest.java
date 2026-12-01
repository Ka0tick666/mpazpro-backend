package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record AlternativaRequest(

    @NotBlank
    @Size(max = 500)
    String texto,

    @Size(max = 500)
    String imagenUrl,

    @NotNull
    Boolean correcta

) {}
