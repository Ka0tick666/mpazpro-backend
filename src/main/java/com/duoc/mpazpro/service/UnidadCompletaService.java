package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.model.enums.EstadoMaterial;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UnidadCompletaService {

    private final CurriculoService curriculoService;
    private final MaterialService materialService;
    private final PublicacionService publicacionService;
    private final AsignacionService asignacionService;

    public UnidadResponse crear(
            UnidadCompletaRequest r,
            String correo
    ) {

        var unidad = curriculoService.crearUnidad(
            new UnidadRequest(
                r.asignaturaId(),
                r.titulo(),
                r.descripcion(),
                r.orden()
            )
        );

        var objetivo = curriculoService.crearObjetivo(
            new ObjetivoRequest(
                unidad.id(),
                r.codigoObjetivo(),
                r.tituloObjetivo(),
                r.descripcionObjetivo(),
                null,
                "Objetivo propuesto por docente",
                "DEMO-1.0",
                true
            )
        );

        var material = materialService.crear(
            new MaterialRequest(
                objetivo.id(),
                r.tituloMaterial(),
                r.contenido(),
                r.imagenUrl(),
                r.audioUrl(),
                r.ejemploGuiado(),
                r.instrucciones(),
                r.origenRecurso(),
                1
            ),
            correo
        );

        materialService.enviarRevision(
            material.id(),
            correo
        );

        var pendiente = publicacionService.cambiarEstado(
            unidad.id(),
            EstadoMaterial.EN_REVISION
        );

        asignacionService.crearPendiente(
            new AsignacionRequest(
                r.estudianteId(),
                objetivo.id(),
                null,
                null,
                r.maxIntentos()
            ),
            correo
        );

        return pendiente;
    }
}