package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.RevisionMaterialRequest;
import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class AprobacionUnidadService {

    private final UnidadRepository unidadRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final MaterialEducativoRepository materialRepository;
    private final MaterialService materialService;
    private final PublicacionService publicacionService;

    public UnidadResponse aprobar(Long id, String correo) {

        var unidad = unidadRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Unidad no encontrada"
            ));

        if (unidad.getEstado() != EstadoMaterial.EN_REVISION) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La unidad debe estar pendiente de revision"
            );
        }

        var objetivos = objetivoRepository
            .findByUnidadIdAndActivoTrue(id);

        for (var objetivo : objetivos) {
            var materiales = materialRepository
                .findByObjetivoIdOrderByOrdenAsc(objetivo.getId());

            for (var material : materiales) {
                if (material.getEstado() == EstadoMaterial.EN_REVISION) {
                    materialService.revisar(
                        material.getId(),
                        new RevisionMaterialRequest(
                            EstadoMaterial.AUTORIZADO,
                            "Autorizado mediante revision integral UTP"
                        ),
                        correo
                    );
                }
            }
        }

        publicacionService.cambiarEstado(
            id, EstadoMaterial.AUTORIZADO
        );

        for (var objetivo : objetivos) {
            var materiales = materialRepository
                .findByObjetivoIdOrderByOrdenAsc(objetivo.getId());

            for (var material : materiales) {
                if (material.getEstado() == EstadoMaterial.AUTORIZADO) {
                    materialService.revisar(
                        material.getId(),
                        new RevisionMaterialRequest(
                            EstadoMaterial.PUBLICADO,
                            "Publicado mediante aprobacion integral UTP"
                        ),
                        correo
                    );
                }
            }
        }

        return publicacionService.cambiarEstado(
            id, EstadoMaterial.PUBLICADO
        );
    }
}