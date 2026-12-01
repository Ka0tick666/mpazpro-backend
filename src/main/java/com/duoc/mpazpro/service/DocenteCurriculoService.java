package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.*;
import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocenteCurriculoService {

    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final MaterialEducativoRepository materialRepository;

    public List<AsignaturaResponse> asignaturas() {

        return asignaturaRepository
            .findByActivaTrueOrderByIdAsc()
            .stream()
            .map(a -> new AsignaturaResponse(
                a.getId(),
                a.getNombre(),
                a.getDescripcion(),
                a.getNivel(),
                a.getColor(),
                a.getIcono(),
                a.getActiva()
            ))
            .toList();
    }

    public List<UnidadResponse> unidades(Long asignaturaId) {

        return unidadRepository
            .findByAsignaturaIdOrderByOrdenAsc(asignaturaId)
            .stream()
            .filter(u ->
                Boolean.TRUE.equals(
                    u.getAsignatura().getActiva()
                )
            )
            .filter(u -> visible(u.getEstado()))
            .map(u -> new UnidadResponse(
                u.getId(),
                u.getAsignatura().getId(),
                u.getTitulo(),
                u.getDescripcion(),
                u.getOrden(),
                u.getEstado()
            ))
            .toList();
    }

    public List<ObjetivoResponse> objetivos(Long unidadId) {

        verificarUnidad(unidadId);

        return objetivoRepository
            .findByUnidadIdAndActivoTrue(unidadId)
            .stream()
            .map(o -> new ObjetivoResponse(
                o.getId(),
                o.getUnidad().getId(),
                o.getCodigo(),
                o.getTitulo(),
                o.getDescripcion(),
                o.getEje(),
                o.getReferenciaCurricular(),
                o.getVersionCurricular(),
                o.getActivo()
            ))
            .toList();
    }

    public List<MaterialResponse> materiales(Long objetivoId) {

        ObjetivoAprendizaje objetivo = objetivoRepository
            .findById(objetivoId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                )
            );

        verificarUnidad(objetivo.getUnidad().getId());

        if (!Boolean.TRUE.equals(objetivo.getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Objetivo no disponible"
            );
        }

        return materialRepository
            .findByObjetivoIdOrderByOrdenAsc(objetivoId)
            .stream()
            .filter(m -> visible(m.getEstado()))
            .map(m -> new MaterialResponse(
                m.getId(),
                m.getObjetivo().getId(),
                m.getAutor().getId(),
                m.getAutor().getNombre() + " "
                    + m.getAutor().getApellido(),
                m.getTitulo(),
                m.getContenido(),
                m.getImagenUrl(),
                m.getAudioUrl(),
                m.getEjemploGuiado(),
                m.getInstrucciones(),
                m.getOrigenRecurso(),
                m.getOrden(),
                m.getEstado(),
                null,
                m.getFechaCreacion(),
                m.getFechaRevision(),
                m.getFechaPublicacion()
            ))
            .toList();
    }

    private boolean visible(EstadoMaterial estado) {

        return estado == EstadoMaterial.AUTORIZADO
            || estado == EstadoMaterial.PUBLICADO;
    }

    private void verificarUnidad(Long id) {

        Unidad unidad = unidadRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Unidad no encontrada"
                )
            );

        if (!visible(unidad.getEstado())
                || !Boolean.TRUE.equals(
                    unidad.getAsignatura().getActiva()
                )) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Unidad no disponible"
            );
        }
    }
}
