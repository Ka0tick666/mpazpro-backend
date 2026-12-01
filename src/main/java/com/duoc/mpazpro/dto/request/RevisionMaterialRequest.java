package com.duoc.mpazpro.dto.request;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import jakarta.validation.constraints.NotNull;

public record RevisionMaterialRequest(
    @NotNull
    EstadoMaterial estado,
    String observacion
) {}
