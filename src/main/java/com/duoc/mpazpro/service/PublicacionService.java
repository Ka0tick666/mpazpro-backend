package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.UnidadResponse;
import com.duoc.mpazpro.model.Unidad;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class PublicacionService {

    private final UnidadRepository unidadRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final MaterialEducativoRepository materialRepository;

    public UnidadResponse cambiarEstado(
            Long id,
            EstadoMaterial nuevo
    ) {

        Unidad unidad = unidadRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Unidad no encontrada"
                )
            );

        EstadoMaterial anterior = unidad.getEstado();

        boolean permitido = switch (nuevo) {

            case EN_REVISION ->
                anterior == EstadoMaterial.BORRADOR
                || anterior == EstadoMaterial.RECHAZADO;

            case AUTORIZADO, RECHAZADO ->
                anterior == EstadoMaterial.EN_REVISION;

            case PUBLICADO ->
                anterior == EstadoMaterial.AUTORIZADO;

            case DESHABILITADO ->
                anterior == EstadoMaterial.PUBLICADO
                || anterior == EstadoMaterial.AUTORIZADO;

            case BORRADOR ->
                anterior == EstadoMaterial.DESHABILITADO;
        };

        if (!permitido && anterior != nuevo) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede cambiar la unidad de " + anterior + " a " + nuevo
            );
        }

        if (nuevo == EstadoMaterial.AUTORIZADO
                || nuevo == EstadoMaterial.PUBLICADO) {

            if (!Boolean.TRUE.equals(
                    unidad.getAsignatura().getActiva()
            )) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La asignatura esta desactivada"
                );
            }

            var objetivos = objetivoRepository
                .findByUnidadIdAndActivoTrue(id);

            if (objetivos.isEmpty()) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La unidad necesita objetivos activos"
                );
            }

            for (var objetivo : objetivos) {

                boolean tieneMaterial = materialRepository
                    .findByObjetivoIdOrderByOrdenAsc(
                        objetivo.getId()
                    )
                    .stream()
                    .anyMatch(m ->
                        m.getEstado() == EstadoMaterial.PUBLICADO
                        || (
                            nuevo == EstadoMaterial.AUTORIZADO
                            && m.getEstado()
                                == EstadoMaterial.AUTORIZADO
                        )
                    );

                if (!tieneMaterial) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El objetivo " + objetivo.getTitulo() + " necesita material " + (nuevo == EstadoMaterial.PUBLICADO ? "publicado" : "autorizado o publicado")
                    );
                }
            }
        }

        unidad.setEstado(nuevo);
        unidadRepository.save(unidad);

        return new UnidadResponse(
            unidad.getId(),
            unidad.getAsignatura().getId(),
            unidad.getTitulo(),
            unidad.getDescripcion(),
            unidad.getOrden(),
            unidad.getEstado()
        );
    }
}
