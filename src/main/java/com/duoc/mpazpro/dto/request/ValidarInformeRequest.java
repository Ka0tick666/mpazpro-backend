package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record ValidarInformeRequest(

    @NotBlank
    @Size(max = 3000)
    String observacion

) {}
