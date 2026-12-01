package com.duoc.mpazpro.dto.request;

import jakarta.validation.constraints.*;

public record AsignaturaRequest(

    @NotBlank
    @Size(max = 150)
    String nombre,

    @Size(max = 500)
    String descripcion,

    String color,

    String icono,

    Boolean activa

) {}
