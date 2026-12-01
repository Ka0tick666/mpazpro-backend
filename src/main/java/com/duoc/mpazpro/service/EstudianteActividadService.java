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

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class EstudianteActividadService {

    private final AsignacionService asignacionService;
    private final ActividadRepository actividadRepository;
    private final PreguntaRepository preguntaRepository;
    private final AlternativaRepository alternativaRepository;
    private final ActividadEvaluacionService educativoService;
    private final ProgresoService progresoService;

    @Transactional(readOnly = true)
    public List<ActividadResponse> listar(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        return actividadRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                asignacion.getObjetivo().getId(),
                EstadoMaterial.PUBLICADO
            )
            .stream()
            .map(a ->
                educativoService.convertirActividad(a, false)
            )
            .toList();
    }

    public ResultadoActividadResponse responder(
            Long asignacionId,
            Long actividadId,
            EntregaActividadRequest request,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        Actividad actividad = actividadRepository
            .findById(actividadId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Actividad no encontrada"
                )
            );

        if (!actividad.getObjetivo().getId()
                .equals(asignacion.getObjetivo().getId())
                || actividad.getEstado()
                    != EstadoMaterial.PUBLICADO) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Actividad no disponible"
            );
        }

        List<Pregunta> preguntas = preguntaRepository
            .findByActividadIdOrderByOrdenAsc(actividadId);

        Map<Long, Long> respuestas = new HashMap<>();

        for (var respuesta : request.respuestas()) {

            if (respuestas.putIfAbsent(
                    respuesta.preguntaId(),
                    respuesta.alternativaId()
                ) != null) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pregunta duplicada"
                );
            }
        }

        if (preguntas.isEmpty()
                || respuestas.size() != preguntas.size()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes responder todas las preguntas"
            );
        }

        int correctas = 0;
        int puntajeObtenido = 0;
        int puntajeTotal = 0;

        List<CorreccionPreguntaResponse> correcciones =
            new ArrayList<>();

        for (Pregunta pregunta : preguntas) {

            Long alternativaId = respuestas.get(pregunta.getId());

            if (alternativaId == null) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Falta una respuesta"
                );
            }

            List<Alternativa> alternativas = alternativaRepository
                .findByPreguntaIdOrderByOrdenAsc(pregunta.getId());

            Alternativa seleccionada = alternativas.stream()
                .filter(a -> a.getId().equals(alternativaId))
                .findFirst()
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Alternativa invalida"
                    )
                );

            Alternativa correcta = alternativas.stream()
                .filter(a -> Boolean.TRUE.equals(a.getCorrecta()))
                .findFirst()
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Pregunta sin respuesta correcta"
                    )
                );

            boolean acierto = seleccionada.getId()
                .equals(correcta.getId());

            int puntos = acierto ? pregunta.getPuntaje() : 0;

            if (acierto) {
                correctas++;
            }

            puntajeObtenido += puntos;
            puntajeTotal += pregunta.getPuntaje();

            correcciones.add(
                new CorreccionPreguntaResponse(
                    pregunta.getId(),
                    seleccionada.getId(),
                    correcta.getId(),
                    acierto,
                    pregunta.getExplicacion(),
                    puntos
                )
            );
        }

        boolean completada = correctas == preguntas.size();

        if (completada) {

            TipoContenido tipo =
                actividad.getTipo() == TipoActividad.DESAFIO
                    ? TipoContenido.DESAFIO
                    : TipoContenido.ACTIVIDAD;

            progresoService.registrar(
                asignacion,
                tipo,
                actividadId
            );
        }

        ProgresoResponse progreso =
            progresoService.recalcular(asignacion);

        return new ResultadoActividadResponse(
            actividadId,
            correctas,
            preguntas.size() - correctas,
            puntajeObtenido,
            puntajeTotal,
            completada,
            correcciones,
            progreso
        );
    }
}
