package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.*;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ActividadEvaluacionService {

    private final ActividadRepository actividadRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final PreguntaRepository preguntaRepository;
    private final AlternativaRepository alternativaRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;

    public ActividadResponse crearActividad(
            ActividadRequest request
    ) {

        Actividad actividad = actividadRepository.save(
            Actividad.builder()
                .objetivo(buscarObjetivo(request.objetivoId()))
                .titulo(request.titulo())
                .instrucciones(request.instrucciones())
                .tipo(request.tipo())
                .dificultad(request.dificultad())
                .orden(request.orden())
                .estado(EstadoMaterial.BORRADOR)
                .build()
        );

        guardarPreguntas(
            request.preguntas(),
            actividad,
            null
        );

        return convertirActividad(actividad, true);
    }

    public EvaluacionResponse crearEvaluacion(
            EvaluacionRequest request
    ) {

        Evaluacion evaluacion = evaluacionRepository.save(
            Evaluacion.builder()
                .objetivo(buscarObjetivo(request.objetivoId()))
                .titulo(request.titulo())
                .instrucciones(request.instrucciones())
                .maxIntentos(request.maxIntentos())
                .estado(EstadoMaterial.BORRADOR)
                .build()
        );

        guardarPreguntas(
            request.preguntas(),
            null,
            evaluacion
        );

        return convertirEvaluacion(evaluacion, true);
    }

    private void guardarPreguntas(
            List<PreguntaRequest> preguntas,
            Actividad actividad,
            Evaluacion evaluacion
    ) {

        int ordenPregunta = 1;

        for (PreguntaRequest request : preguntas) {

            long correctas = request.alternativas()
                .stream()
                .filter(a -> Boolean.TRUE.equals(a.correcta()))
                .count();

            if (correctas != 1) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cada pregunta debe tener una alternativa correcta"
                );
            }

            Pregunta pregunta = preguntaRepository.save(
                Pregunta.builder()
                    .actividad(actividad)
                    .evaluacion(evaluacion)
                    .enunciado(request.enunciado())
                    .imagenUrl(request.imagenUrl())
                    .audioUrl(request.audioUrl())
                    .explicacion(request.explicacion())
                    .puntaje(request.puntaje())
                    .orden(ordenPregunta++)
                    .build()
            );

            int ordenAlternativa = 1;

            for (AlternativaRequest alternativa :
                    request.alternativas()) {

                alternativaRepository.save(
                    Alternativa.builder()
                        .pregunta(pregunta)
                        .texto(alternativa.texto())
                        .imagenUrl(alternativa.imagenUrl())
                        .correcta(alternativa.correcta())
                        .orden(ordenAlternativa++)
                        .build()
                );
            }
        }
    }

    @Transactional(readOnly = true)
    public List<ActividadResponse> listarActividades(
            Long objetivoId
    ) {

        return actividadRepository
            .findByObjetivoIdOrderByOrdenAsc(objetivoId)
            .stream()
            .map(a -> convertirActividad(a, true))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarEvaluaciones(
            Long objetivoId
    ) {

        return evaluacionRepository
            .findByObjetivoId(objetivoId)
            .stream()
            .map(e -> convertirEvaluacion(e, true))
            .toList();
    }

    public ActividadResponse cambiarEstadoActividad(
            Long id,
            EstadoMaterial estado
    ) {

        Actividad actividad = actividadRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Actividad no encontrada"
                )
            );

        validarTransicion(actividad.getEstado(), estado);

        actividad.setEstado(estado);
        actividadRepository.save(actividad);

        return convertirActividad(actividad, true);
    }

    public EvaluacionResponse cambiarEstadoEvaluacion(
            Long id,
            EstadoMaterial estado
    ) {

        Evaluacion evaluacion = evaluacionRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Evaluacion no encontrada"
                )
            );

        validarTransicion(evaluacion.getEstado(), estado);

        evaluacion.setEstado(estado);
        evaluacionRepository.save(evaluacion);

        return convertirEvaluacion(evaluacion, true);
    }

    private void validarTransicion(
            EstadoMaterial anterior,
            EstadoMaterial nuevo
    ) {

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

        if (!permitido) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cambio de estado no permitido"
            );
        }
    }

    private ObjetivoAprendizaje buscarObjetivo(Long id) {

        ObjetivoAprendizaje objetivo = objetivoRepository
            .findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                )
            );

        if (!Boolean.TRUE.equals(objetivo.getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Objetivo desactivado"
            );
        }

        return objetivo;
    }

    public ActividadResponse convertirActividad(
            Actividad a,
            boolean mostrarRespuestas
    ) {

        List<PreguntaResponse> preguntas = preguntaRepository
            .findByActividadIdOrderByOrdenAsc(a.getId())
            .stream()
            .map(p -> convertirPregunta(p, mostrarRespuestas))
            .toList();

        return new ActividadResponse(
            a.getId(),
            a.getObjetivo().getId(),
            a.getTitulo(),
            a.getInstrucciones(),
            a.getTipo(),
            a.getDificultad(),
            a.getOrden(),
            a.getEstado(),
            preguntas
        );
    }

    public EvaluacionResponse convertirEvaluacion(
            Evaluacion e,
            boolean mostrarRespuestas
    ) {

        List<PreguntaResponse> preguntas = preguntaRepository
            .findByEvaluacionIdOrderByOrdenAsc(e.getId())
            .stream()
            .map(p -> convertirPregunta(p, mostrarRespuestas))
            .toList();

        return new EvaluacionResponse(
            e.getId(),
            e.getObjetivo().getId(),
            e.getTitulo(),
            e.getInstrucciones(),
            e.getMaxIntentos(),
            e.getEstado(),
            preguntas
        );
    }

    private PreguntaResponse convertirPregunta(
            Pregunta p,
            boolean mostrarRespuestas
    ) {

        List<AlternativaResponse> alternativas =
            alternativaRepository
                .findByPreguntaIdOrderByOrdenAsc(p.getId())
                .stream()
                .map(a -> new AlternativaResponse(
                    a.getId(),
                    a.getTexto(),
                    a.getImagenUrl(),
                    mostrarRespuestas ? a.getCorrecta() : null,
                    a.getOrden()
                ))
                .toList();

        return new PreguntaResponse(
            p.getId(),
            p.getEnunciado(),
            p.getImagenUrl(),
            p.getAudioUrl(),
            mostrarRespuestas ? p.getExplicacion() : null,
            p.getPuntaje(),
            p.getOrden(),
            alternativas
        );
    }
}
