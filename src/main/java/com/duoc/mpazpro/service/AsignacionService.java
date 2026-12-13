package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.AsignacionRequest;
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

@Service
@RequiredArgsConstructor
@Transactional
public class AsignacionService {

    private final AsignacionRepository asignacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final MaterialEducativoRepository materialRepository;
    private final ProgresoEstudianteRepository progresoRepository;

    public AsignacionResponse crear(
            AsignacionRequest request,
            String correo
    ) {
        return crearInterna(request, correo, false);
    }

    public AsignacionResponse crearPendiente(
            AsignacionRequest request,
            String correo
    ) {
        return crearInterna(request, correo, true);
    }

    private AsignacionResponse crearInterna(
            AsignacionRequest request,
            String correo,
            boolean pendiente
    ) {

        Usuario docente = buscarUsuario(correo);

        verificarRol(docente, Rol.DOCENTE);

        Usuario estudiante = usuarioRepository
            .findById(request.estudianteId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Estudiante no encontrado"
                )
            );

        verificarRol(estudiante, Rol.ESTUDIANTE);

        ObjetivoAprendizaje objetivo = objetivoRepository
            .findById(request.objetivoId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                )
            );

        if (!Boolean.TRUE.equals(objetivo.getActivo())
                || !Boolean.TRUE.equals(
                    objetivo.getUnidad().getAsignatura().getActiva()
                )
                || (!pendiente && objetivo.getUnidad().getEstado()
                    != EstadoMaterial.PUBLICADO)
                || (pendiente && objetivo.getUnidad().getEstado()
                    != EstadoMaterial.EN_REVISION)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El contenido curricular no esta publicado"
            );
        }

        boolean tieneMaterial = !materialRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                objetivo.getId(),
                pendiente ? EstadoMaterial.EN_REVISION
                          : EstadoMaterial.PUBLICADO
            )
            .isEmpty();

        if (!tieneMaterial) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El objetivo no tiene material publicado"
            );
        }

        if (asignacionRepository
                .existsByEstudianteIdAndObjetivoIdAndActivaTrue(
                    estudiante.getId(),
                    objetivo.getId()
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El estudiante ya tiene este objetivo asignado"
            );
        }

        LocalDateTime desde = request.disponibleDesde() == null
            ? LocalDateTime.now()
            : request.disponibleDesde();

        LocalDateTime hasta = request.disponibleHasta();

        if (hasta != null && !hasta.isAfter(desde)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La fecha final debe ser posterior a la inicial"
            );
        }

        Asignacion asignacion = asignacionRepository.save(
            Asignacion.builder()
                .docente(docente)
                .estudiante(estudiante)
                .objetivo(objetivo)
                .disponibleDesde(desde)
                .disponibleHasta(hasta)
                .maxIntentos(request.maxIntentos())
                .activa(true)
                .build()
        );

        progresoRepository.save(
            ProgresoEstudiante.builder()
                .asignacion(asignacion)
                .porcentaje(0.0)
                .build()
        );

        return convertir(asignacion);
    }

    @Transactional(readOnly = true)
    public List<AsignacionResponse> listarDocente(
            String correo
    ) {

        Usuario docente = buscarUsuario(correo);
        verificarRol(docente, Rol.DOCENTE);

        return asignacionRepository
            .findByDocenteIdAndActivaTrue(docente.getId())
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AsignacionResponse> listarEstudiante(
            String correo
    ) {

        Usuario estudiante = buscarUsuario(correo);
        verificarRol(estudiante, Rol.ESTUDIANTE);

        return asignacionRepository
            .findByEstudianteIdAndActivaTrue(estudiante.getId())
            .stream()
            .filter(this::disponible)
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarEstudiantes() {

        return usuarioRepository
            .findByRolAndActivoTrue(Rol.ESTUDIANTE)
            .stream()
            .map(u -> new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreo(),
                u.getRol(),
                u.getActivo()
            ))
            .toList();
    }

    public void desactivar(Long id, String correo) {

        Usuario docente = buscarUsuario(correo);
        verificarRol(docente, Rol.DOCENTE);

        Asignacion asignacion = buscarAsignacion(id);

        if (!asignacion.getDocente().getId()
                .equals(docente.getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos sobre esta asignacion"
            );
        }

        asignacion.setActiva(false);
        asignacionRepository.save(asignacion);
    }

    public Asignacion verificarAccesoEstudiante(
            Long id,
            String correo
    ) {

        Usuario estudiante = buscarUsuario(correo);
        verificarRol(estudiante, Rol.ESTUDIANTE);

        Asignacion asignacion = buscarAsignacion(id);

        if (!asignacion.getEstudiante().getId()
                .equals(estudiante.getId())
                || !disponible(asignacion)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Contenido no disponible"
            );
        }

        return asignacion;
    }

    private boolean disponible(Asignacion a) {

        LocalDateTime ahora = LocalDateTime.now();

        return Boolean.TRUE.equals(a.getActiva())
            && Boolean.TRUE.equals(a.getObjetivo().getActivo())
            && Boolean.TRUE.equals(
                a.getObjetivo().getUnidad().getAsignatura().getActiva()
            )
            && a.getObjetivo().getUnidad().getEstado()
                == EstadoMaterial.PUBLICADO
            && (a.getDisponibleDesde() == null
                || !ahora.isBefore(a.getDisponibleDesde()))
            && (a.getDisponibleHasta() == null
                || !ahora.isAfter(a.getDisponibleHasta()));
    }

    private Usuario buscarUsuario(String correo) {

        return usuarioRepository
            .findByCorreoIgnoreCase(correo)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
                )
            );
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

    private void verificarRol(Usuario usuario, Rol rol) {

        if (usuario.getRol() != rol
                || !Boolean.TRUE.equals(usuario.getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Usuario no autorizado"
            );
        }
    }

    private AsignacionResponse convertir(Asignacion a) {

        Double progreso = progresoRepository
            .findByAsignacionId(a.getId())
            .map(ProgresoEstudiante::getPorcentaje)
            .orElse(0.0);

        return new AsignacionResponse(
            a.getId(),
            a.getDocente().getId(),
            a.getDocente().getNombre() + " "
                + a.getDocente().getApellido(),
            a.getEstudiante().getId(),
            a.getEstudiante().getNombre() + " "
                + a.getEstudiante().getApellido(),
            a.getObjetivo().getId(),
            a.getObjetivo().getTitulo(),
            a.getObjetivo().getUnidad().getAsignatura().getId(),
            a.getObjetivo().getUnidad().getAsignatura().getNombre(),
            a.getObjetivo().getUnidad().getId(),
            a.getObjetivo().getUnidad().getTitulo(),
            a.getFechaAsignacion(),
            a.getDisponibleDesde(),
            a.getDisponibleHasta(),
            a.getMaxIntentos(),
            progreso,
            a.getActiva()
        );
    }
}
