package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.ProgresoResponse;
import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.*;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgresoService {

    private final AsignacionService asignacionService;
    private final ProgresoEstudianteRepository progresoRepository;
    private final ContenidoCompletadoRepository completadoRepository;
    private final MaterialEducativoRepository materialRepository;
    private final ActividadRepository actividadRepository;
    private final EvaluacionRepository evaluacionRepository;

    public ProgresoResponse consultar(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        return recalcular(asignacion);
    }

    public ProgresoResponse completarMaterial(
            Long asignacionId,
            Long materialId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        MaterialEducativo material = materialRepository
            .findById(materialId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Material no encontrado"
                )
            );

        if (!material.getObjetivo().getId()
                .equals(asignacion.getObjetivo().getId())
                || material.getEstado()
                    != EstadoMaterial.PUBLICADO) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Material no disponible"
            );
        }

        registrar(
            asignacion,
            TipoContenido.MATERIAL,
            materialId
        );

        return recalcular(asignacion);
    }

    public void registrar(
            Asignacion asignacion,
            TipoContenido tipo,
            Long contenidoId
    ) {

        boolean existe = completadoRepository
            .existsByAsignacionIdAndTipoAndContenidoId(
                asignacion.getId(),
                tipo,
                contenidoId
            );

        if (!existe) {

            completadoRepository.save(
                ContenidoCompletado.builder()
                    .asignacion(asignacion)
                    .tipo(tipo)
                    .contenidoId(contenidoId)
                    .build()
            );
        }
    }

    public boolean estaCompletado(
            Long asignacionId,
            TipoContenido tipo,
            Long contenidoId
    ) {

        return completadoRepository
            .existsByAsignacionIdAndTipoAndContenidoId(
                asignacionId,
                tipo,
                contenidoId
            );
    }

    public ProgresoResponse recalcular(Asignacion asignacion) {

        Long objetivoId = asignacion.getObjetivo().getId();

        var materiales = materialRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                objetivoId,
                EstadoMaterial.PUBLICADO
            );

        var actividades = actividadRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                objetivoId,
                EstadoMaterial.PUBLICADO
            );

        var evaluaciones = evaluacionRepository
            .findByObjetivoIdAndEstado(
                objetivoId,
                EstadoMaterial.PUBLICADO
            );

        Set<String> completados = new HashSet<>();

        completadoRepository
            .findByAsignacionId(asignacion.getId())
            .forEach(c ->
                completados.add(
                    c.getTipo().name() + ":" + c.getContenidoId()
                )
            );

        int totalMateriales = materiales.size();

        int materialesRevisados = (int) materiales.stream()
            .filter(m ->
                completados.contains("MATERIAL:" + m.getId())
            )
            .count();

        int totalActividades = (int) actividades.stream()
            .filter(a -> a.getTipo() == TipoActividad.PRACTICA)
            .count();

        int totalDesafios = (int) actividades.stream()
            .filter(a -> a.getTipo() == TipoActividad.DESAFIO)
            .count();

        int actividadesCompletadas = (int) actividades.stream()
            .filter(a -> a.getTipo() == TipoActividad.PRACTICA)
            .filter(a ->
                completados.contains("ACTIVIDAD:" + a.getId())
            )
            .count();

        int desafiosCompletados = (int) actividades.stream()
            .filter(a -> a.getTipo() == TipoActividad.DESAFIO)
            .filter(a ->
                completados.contains("DESAFIO:" + a.getId())
            )
            .count();

        int evaluacionesCompletadas = (int) evaluaciones.stream()
            .filter(e ->
                completados.contains("EVALUACION:" + e.getId())
            )
            .count();

        boolean evaluacionCompletada =
            !evaluaciones.isEmpty()
            && evaluacionesCompletadas == evaluaciones.size();

        int total = totalMateriales
            + totalActividades
            + totalDesafios
            + evaluaciones.size();

        int realizados = materialesRevisados
            + actividadesCompletadas
            + desafiosCompletados
            + evaluacionesCompletadas;

        double porcentaje = total == 0
            ? 0.0
            : Math.round(
                (realizados * 100.0 / total) * 100.0
            ) / 100.0;

        ProgresoEstudiante progreso = progresoRepository
            .findByAsignacionId(asignacion.getId())
            .orElseGet(() ->
                ProgresoEstudiante.builder()
                    .asignacion(asignacion)
                    .build()
            );

        progreso.setMaterialesRevisados(materialesRevisados);
        progreso.setActividadesCompletadas(actividadesCompletadas);
        progreso.setDesafiosCompletados(desafiosCompletados);
        progreso.setEvaluacionCompletada(evaluacionCompletada);
        progreso.setPorcentaje(porcentaje);
        progreso.setUltimaActualizacion(LocalDateTime.now());

        progresoRepository.save(progreso);

        return new ProgresoResponse(
            asignacion.getId(),
            materialesRevisados,
            totalMateriales,
            actividadesCompletadas,
            totalActividades,
            desafiosCompletados,
            totalDesafios,
            evaluacionCompletada,
            evaluaciones.size(),
            porcentaje,
            progreso.getUltimaActualizacion()
        );
    }
}
