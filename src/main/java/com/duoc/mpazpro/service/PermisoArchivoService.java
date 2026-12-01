package com.duoc.mpazpro.service;

import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.*;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermisoArchivoService {

    private final MaterialEducativoRepository materialRepository;
    private final AsignacionRepository asignacionRepository;

    public boolean puedeDescargar(
            Usuario usuario,
            ArchivoRecurso archivo
    ) {

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            return false;
        }

        if (usuario.getRol() == Rol.UTP) {
            return true;
        }

        if (usuario.getRol() == Rol.DOCENTE
                && archivo.getAutor().getId()
                    .equals(usuario.getId())) {

            return true;
        }

        String url = "/api/archivos/"
            + archivo.getNombreArchivo();

        var materiales = materialRepository
            .findByImagenUrlOrAudioUrl(url, url);

        if (usuario.getRol() == Rol.DOCENTE) {

            return materiales.stream()
                .anyMatch(this::visibleDocente);
        }

        if (usuario.getRol() == Rol.ESTUDIANTE) {

            var asignaciones = asignacionRepository
                .findByEstudianteIdAndActivaTrue(
                    usuario.getId()
                );

            return materiales.stream()
                .filter(this::visibleEstudiante)
                .anyMatch(m ->
                    asignaciones.stream()
                        .anyMatch(a ->
                            a.getObjetivo().getId()
                                .equals(m.getObjetivo().getId())
                            && asignacionVigente(a)
                        )
                );
        }

        return false;
    }

    private boolean visibleDocente(MaterialEducativo material) {

        var objetivo = material.getObjetivo();
        var unidad = objetivo.getUnidad();

        return Boolean.TRUE.equals(objetivo.getActivo())
            && Boolean.TRUE.equals(
                unidad.getAsignatura().getActiva()
            )
            && (
                unidad.getEstado() == EstadoMaterial.AUTORIZADO
                || unidad.getEstado() == EstadoMaterial.PUBLICADO
            )
            && (
                material.getEstado() == EstadoMaterial.AUTORIZADO
                || material.getEstado() == EstadoMaterial.PUBLICADO
            );
    }

    private boolean visibleEstudiante(MaterialEducativo material) {

        var objetivo = material.getObjetivo();
        var unidad = objetivo.getUnidad();

        return Boolean.TRUE.equals(objetivo.getActivo())
            && Boolean.TRUE.equals(
                unidad.getAsignatura().getActiva()
            )
            && unidad.getEstado() == EstadoMaterial.PUBLICADO
            && material.getEstado() == EstadoMaterial.PUBLICADO;
    }

    private boolean asignacionVigente(Asignacion asignacion) {

        LocalDateTime ahora = LocalDateTime.now();

        return Boolean.TRUE.equals(asignacion.getActiva())
            && (
                asignacion.getDisponibleDesde() == null
                || !ahora.isBefore(
                    asignacion.getDisponibleDesde()
                )
            )
            && (
                asignacion.getDisponibleHasta() == null
                || !ahora.isAfter(
                    asignacion.getDisponibleHasta()
                )
            );
    }
}
