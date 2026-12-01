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

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class EstudianteEvaluacionService {

    private final AsignacionService asignacionService;
    private final AsignacionRepository asignacionRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final ActividadRepository actividadRepository;
    private final PreguntaRepository preguntaRepository;
    private final AlternativaRepository alternativaRepository;
    private final IntentoEvaluacionRepository intentoRepository;
    private final RespuestaEstudianteRepository respuestaRepository;
    private final ActividadEvaluacionService educativoService;
    private final ProgresoService progresoService;

    @Transactional(readOnly = true)
    public List<EvaluacionDisponibleResponse> listar(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        boolean desbloqueada = desafiosCompletados(asignacion);

        return evaluacionRepository
            .findByObjetivoIdAndEstado(
                asignacion.getObjetivo().getId(),
                EstadoMaterial.PUBLICADO
            )
            .stream()
            .map(e -> {

                int utilizados = (int) intentoRepository
                    .countByAsignacionIdAndEvaluacionId(
                        asignacionId,
                        e.getId()
                    );

                int permitidos = Math.min(
                    asignacion.getMaxIntentos(),
                    e.getMaxIntentos()
                );

                boolean completada =
                    progresoService.estaCompletado(
                        asignacionId,
                        TipoContenido.EVALUACION,
                        e.getId()
                    );

                EvaluacionResponse evaluacion =
                    educativoService.convertirEvaluacion(
                        e, false
                    );

                if (!desbloqueada || utilizados >= permitidos) {

                    evaluacion = new EvaluacionResponse(
                        e.getId(),
                        e.getObjetivo().getId(),
                        e.getTitulo(),
                        e.getInstrucciones(),
                        e.getMaxIntentos(),
                        e.getEstado(),
                        List.of()
                    );
                }

                return new EvaluacionDisponibleResponse(
                    evaluacion,
                    desbloqueada,
                    utilizados,
                    permitidos,
                    Math.max(0, permitidos - utilizados),
                    completada
                );
            })
            .toList();
    }

    public ResultadoEvaluacionResponse responder(
            Long asignacionId,
            Long evaluacionId,
            EntregaActividadRequest request,
            String correo
    ) {

        asignacionService.verificarAccesoEstudiante(
            asignacionId,
            correo
        );

        Asignacion asignacion = asignacionRepository
            .buscarParaActualizar(asignacionId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Asignacion no encontrada"
                )
            );

        asignacionService.verificarAccesoEstudiante(
            asignacionId,
            correo
        );

        Evaluacion evaluacion = buscarEvaluacion(
            evaluacionId,
            asignacion
        );

        if (!desafiosCompletados(asignacion)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Debes completar los desafios primero"
            );
        }

        int utilizados = (int) intentoRepository
            .countByAsignacionIdAndEvaluacionId(
                asignacionId,
                evaluacionId
            );

        int permitidos = Math.min(
            asignacion.getMaxIntentos(),
            evaluacion.getMaxIntentos()
        );

        if (utilizados >= permitidos) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No quedan intentos disponibles"
            );
        }

        List<Pregunta> preguntas = preguntaRepository
            .findByEvaluacionIdOrderByOrdenAsc(evaluacionId);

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

        IntentoEvaluacion intento = intentoRepository.save(
            IntentoEvaluacion.builder()
                .asignacion(asignacion)
                .evaluacion(evaluacion)
                .numeroIntento(utilizados + 1)
                .finalizado(false)
                .fechaInicio(LocalDateTime.now())
                .build()
        );

        int correctas = 0;
        int puntajeObtenido = 0;
        int puntajeTotal = 0;

        List<CorreccionPreguntaResponse> correcciones =
            new ArrayList<>();

        for (Pregunta pregunta : preguntas) {

            Long alternativaId = respuestas.get(
                pregunta.getId()
            );

            if (alternativaId == null) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Falta responder una pregunta"
                );
            }

            List<Alternativa> alternativas =
                alternativaRepository
                    .findByPreguntaIdOrderByOrdenAsc(
                        pregunta.getId()
                    );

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

            respuestaRepository.save(
                RespuestaEstudiante.builder()
                    .intento(intento)
                    .pregunta(pregunta)
                    .alternativa(seleccionada)
                    .correcta(acierto)
                    .puntaje(puntos)
                    .fechaRespuesta(LocalDateTime.now())
                    .build()
            );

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

        intento.setPuntajeObtenido(puntajeObtenido);
        intento.setPuntajeTotal(puntajeTotal);
        intento.setFinalizado(true);
        intento.setFechaFinalizacion(LocalDateTime.now());

        intentoRepository.save(intento);

        progresoService.registrar(
            asignacion,
            TipoContenido.EVALUACION,
            evaluacionId
        );

        ProgresoResponse progreso =
            progresoService.recalcular(asignacion);

        double rendimiento = puntajeTotal == 0
            ? 0.0
            : Math.round(
                puntajeObtenido * 10000.0 / puntajeTotal
            ) / 100.0;

        return new ResultadoEvaluacionResponse(
            intento.getId(),
            evaluacionId,
            intento.getNumeroIntento(),
            Math.max(0, permitidos - utilizados - 1),
            correctas,
            preguntas.size() - correctas,
            puntajeObtenido,
            puntajeTotal,
            rendimiento,
            correcciones,
            progreso
        );
    }

    @Transactional(readOnly = true)
    public List<IntentoResponse> historial(
            Long asignacionId,
            Long evaluacionId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(asignacionId, correo);

        buscarEvaluacion(evaluacionId, asignacion);

        return intentoRepository
            .findByAsignacionIdAndEvaluacionIdOrderByNumeroIntentoDesc(
                asignacionId,
                evaluacionId
            )
            .stream()
            .map(i -> new IntentoResponse(
                i.getId(),
                i.getEvaluacion().getId(),
                i.getNumeroIntento(),
                i.getPuntajeObtenido(),
                i.getPuntajeTotal(),
                i.getFinalizado(),
                i.getFechaFinalizacion()
            ))
            .toList();
    }

    private boolean desafiosCompletados(
            Asignacion asignacion
    ) {

        List<Actividad> desafios = actividadRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                asignacion.getObjetivo().getId(),
                EstadoMaterial.PUBLICADO
            )
            .stream()
            .filter(a -> a.getTipo() == TipoActividad.DESAFIO)
            .toList();

        return !desafios.isEmpty()
            && desafios.stream().allMatch(a ->
                progresoService.estaCompletado(
                    asignacion.getId(),
                    TipoContenido.DESAFIO,
                    a.getId()
                )
            );
    }

    private Evaluacion buscarEvaluacion(
            Long evaluacionId,
            Asignacion asignacion
    ) {

        Evaluacion evaluacion = evaluacionRepository
            .findById(evaluacionId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Evaluacion no encontrada"
                )
            );

        if (!evaluacion.getObjetivo().getId()
                .equals(asignacion.getObjetivo().getId())
                || evaluacion.getEstado()
                    != EstadoMaterial.PUBLICADO) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Evaluacion no disponible"
            );
        }

        return evaluacion;
    }
}
