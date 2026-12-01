package com.duoc.mpazpro.service;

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
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InformeService {

    private final InformePedagogicoRepository informeRepository;
    private final AsignacionRepository asignacionRepository;
    private final IntentoEvaluacionRepository intentoRepository;
    private final RespuestaEstudianteRepository respuestaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProgresoService progresoService;

    public InformeResponse generar(
            Long intentoId,
            String correo
    ) {

        IntentoEvaluacion intento = intentoRepository
            .findById(intentoId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Intento no encontrado"
                )
            );

        Asignacion asignacion = intento.getAsignacion();

        verificarDocente(asignacion, correo);

        if (!Boolean.TRUE.equals(intento.getFinalizado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La evaluacion no ha finalizado"
            );
        }

        var existente = informeRepository
            .findByIntentoId(intentoId);

        if (existente.isPresent()) {
            return convertir(existente.get());
        }

        List<RespuestaEstudiante> respuestas =
            respuestaRepository.findByIntentoId(intentoId);

        int correctas = (int) respuestas.stream()
            .filter(r -> Boolean.TRUE.equals(r.getCorrecta()))
            .count();

        int incorrectas = respuestas.size() - correctas;

        double rendimiento = intento.getPuntajeTotal() == 0
            ? 0.0
            : Math.round(
                intento.getPuntajeObtenido()
                * 10000.0
                / intento.getPuntajeTotal()
            ) / 100.0;

        String fortalezas = respuestas.stream()
            .filter(r -> Boolean.TRUE.equals(r.getCorrecta()))
            .map(r -> r.getPregunta().getEnunciado())
            .distinct()
            .collect(Collectors.joining("\n- ", "- ", ""));

        String refuerzo = respuestas.stream()
            .filter(r -> !Boolean.TRUE.equals(r.getCorrecta()))
            .map(r -> r.getPregunta().getEnunciado())
            .distinct()
            .collect(Collectors.joining("\n- ", "- ", ""));

        if (correctas == 0) {
            fortalezas =
                "No se registraron respuestas correctas en este intento.";
        }

        if (incorrectas == 0) {
            refuerzo =
                "No se identificaron errores en esta evaluacion.";
        }

        InformePedagogico informe =
            InformePedagogico.builder()
                .asignacion(asignacion)
                .intento(intento)
                .respuestasCorrectas(correctas)
                .respuestasIncorrectas(incorrectas)
                .rendimiento(rendimiento)
                .fortalezas(fortalezas)
                .contenidosPorReforzar(refuerzo)
                .estado(EstadoInforme.PENDIENTE_VALIDACION)
                .fechaGeneracion(LocalDateTime.now())
                .build();

        return convertir(
            informeRepository.save(informe)
        );
    }

    public InformeResponse validar(
            Long informeId,
            String observacion,
            String correo
    ) {

        InformePedagogico informe = buscarInforme(informeId);

        verificarDocente(
            informe.getAsignacion(),
            correo
        );

        if (informe.getEstado() == EstadoInforme.VALIDADO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El informe ya fue validado"
            );
        }

        informe.setObservacionDocente(observacion);
        informe.setEstado(EstadoInforme.VALIDADO);
        informe.setFechaValidacion(LocalDateTime.now());

        return convertir(
            informeRepository.save(informe)
        );
    }

    @Transactional(readOnly = true)
    public List<InformeResponse> listar(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion =
            buscarAsignacion(asignacionId);

        verificarDocente(asignacion, correo);

        return informeRepository
            .findByAsignacionId(asignacionId)
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public InformeResponse obtener(
            Long informeId,
            String correo
    ) {

        InformePedagogico informe =
            buscarInforme(informeId);

        verificarDocente(
            informe.getAsignacion(),
            correo
        );

        return convertir(informe);
    }

    public ProgresoResponse progreso(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion =
            buscarAsignacion(asignacionId);

        verificarDocente(asignacion, correo);

        return progresoService.recalcular(asignacion);
    }

    @Transactional(readOnly = true)
    public List<IntentoResponse> intentos(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion =
            buscarAsignacion(asignacionId);

        verificarDocente(asignacion, correo);

        return intentoRepository
            .findByAsignacionId(asignacionId)
            .stream()
            .filter(i -> Boolean.TRUE.equals(i.getFinalizado()))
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

    private void verificarDocente(
            Asignacion asignacion,
            String correo
    ) {

        Usuario usuario = usuarioRepository
            .findByCorreoIgnoreCase(correo)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
                )
            );

        if (usuario.getRol() != Rol.DOCENTE
                || !Boolean.TRUE.equals(usuario.getActivo())
                || !asignacion.getDocente().getId()
                    .equals(usuario.getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos sobre este estudiante"
            );
        }
    }

    private Asignacion buscarAsignacion(Long id) {

        return asignacionRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Asignacion no encontrada"
                )
            );
    }

    private InformePedagogico buscarInforme(Long id) {

        return informeRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Informe no encontrado"
                )
            );
    }

    private InformeResponse convertir(InformePedagogico i) {

        Asignacion a = i.getAsignacion();

        return new InformeResponse(
            i.getId(),
            a.getId(),
            i.getIntento() == null
                ? null
                : i.getIntento().getId(),
            a.getEstudiante().getNombre() + " "
                + a.getEstudiante().getApellido(),
            a.getDocente().getNombre() + " "
                + a.getDocente().getApellido(),
            a.getObjetivo().getUnidad()
                .getAsignatura().getNombre(),
            a.getObjetivo().getTitulo(),
            i.getRespuestasCorrectas(),
            i.getRespuestasIncorrectas(),
            i.getRendimiento(),
            i.getFortalezas(),
            i.getContenidosPorReforzar(),
            i.getObservacionDocente(),
            i.getEstado(),
            i.getFechaGeneracion(),
            i.getFechaValidacion()
        );
    }
}
