package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.*;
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
@Transactional
public class CurriculoService {

    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;

    // ==========================================
    // ASIGNATURAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<AsignaturaResponse> listarAsignaturas() {

        return asignaturaRepository.findAll()
            .stream()
            .map(this::convertirAsignatura)
            .toList();
    }

    public AsignaturaResponse crearAsignatura(
            AsignaturaRequest request
    ) {

        Asignatura asignatura = Asignatura.builder()
            .nombre(request.nombre())
            .descripcion(request.descripcion())
            .nivel("Primero basico")
            .color(request.color())
            .icono(request.icono())
            .activa(request.activa() == null || request.activa())
            .build();

        return convertirAsignatura(
            asignaturaRepository.save(asignatura)
        );
    }

    public AsignaturaResponse actualizarAsignatura(
            Long id,
            AsignaturaRequest request
    ) {

        Asignatura asignatura = buscarAsignatura(id);

        asignatura.setNombre(request.nombre());
        asignatura.setDescripcion(request.descripcion());
        asignatura.setColor(request.color());
        asignatura.setIcono(request.icono());

        if (request.activa() != null) {
            asignatura.setActiva(request.activa());
        }

        return convertirAsignatura(
            asignaturaRepository.save(asignatura)
        );
    }

    // ==========================================
    // UNIDADES
    // ==========================================

    @Transactional(readOnly = true)
    public List<UnidadResponse> listarUnidades(
            Long asignaturaId
    ) {

        buscarAsignatura(asignaturaId);

        return unidadRepository
            .findByAsignaturaIdOrderByOrdenAsc(asignaturaId)
            .stream()
            .map(this::convertirUnidad)
            .toList();
    }

    public UnidadResponse crearUnidad(
            UnidadRequest request
    ) {

        Asignatura asignatura =
            buscarAsignatura(request.asignaturaId());

        Unidad unidad = Unidad.builder()
            .asignatura(asignatura)
            .titulo(request.titulo())
            .descripcion(request.descripcion())
            .orden(request.orden())
            .estado(EstadoMaterial.BORRADOR)
            .build();

        return convertirUnidad(
            unidadRepository.save(unidad)
        );
    }

    public UnidadResponse actualizarUnidad(
            Long id,
            UnidadRequest request
    ) {

        Unidad unidad = buscarUnidad(id);

        unidad.setAsignatura(
            buscarAsignatura(request.asignaturaId())
        );

        unidad.setTitulo(request.titulo());
        unidad.setDescripcion(request.descripcion());
        unidad.setOrden(request.orden());

        // Las modificaciones requieren una nueva revision.
        unidad.setEstado(EstadoMaterial.BORRADOR);

        return convertirUnidad(
            unidadRepository.save(unidad)
        );
    }

    // ==========================================
    // OBJETIVOS DE APRENDIZAJE
    // ==========================================

    @Transactional(readOnly = true)
    public List<ObjetivoResponse> listarObjetivos(
            Long unidadId
    ) {

        buscarUnidad(unidadId);

        return objetivoRepository.findByUnidadId(unidadId)
            .stream()
            .map(this::convertirObjetivo)
            .toList();
    }

    public ObjetivoResponse crearObjetivo(
            ObjetivoRequest request
    ) {

        ObjetivoAprendizaje objetivo =
            ObjetivoAprendizaje.builder()
                .unidad(buscarUnidad(request.unidadId()))
                .codigo(request.codigo())
                .titulo(request.titulo())
                .descripcion(request.descripcion())
                .eje(request.eje())
                .referenciaCurricular(
                    request.referenciaCurricular()
                )
                .versionCurricular(
                    request.versionCurricular()
                )
                .activo(
                    request.activo() == null || request.activo()
                )
                .build();

        return convertirObjetivo(
            objetivoRepository.save(objetivo)
        );
    }

    public ObjetivoResponse actualizarObjetivo(
            Long id,
            ObjetivoRequest request
    ) {

        ObjetivoAprendizaje objetivo = objetivoRepository
            .findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                )
            );

        Unidad unidadAnterior = objetivo.getUnidad();
        Unidad unidadNueva = buscarUnidad(request.unidadId());

        objetivo.setUnidad(unidadNueva);
        objetivo.setCodigo(request.codigo());
        objetivo.setTitulo(request.titulo());
        objetivo.setDescripcion(request.descripcion());
        objetivo.setEje(request.eje());

        objetivo.setReferenciaCurricular(
            request.referenciaCurricular()
        );

        objetivo.setVersionCurricular(
            request.versionCurricular()
        );

        if (request.activo() != null) {
            objetivo.setActivo(request.activo());
        }

        unidadAnterior.setEstado(EstadoMaterial.BORRADOR);
        unidadNueva.setEstado(EstadoMaterial.BORRADOR);

        return convertirObjetivo(
            objetivoRepository.save(objetivo)
        );
    }

    // ==========================================
    // BUSQUEDAS
    // ==========================================

    private Asignatura buscarAsignatura(Long id) {

        return asignaturaRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Asignatura no encontrada"
                )
            );
    }

    private Unidad buscarUnidad(Long id) {

        return unidadRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Unidad no encontrada"
                )
            );
    }

    // ==========================================
    // CONVERSIONES A DTO
    // ==========================================

    private AsignaturaResponse convertirAsignatura(
            Asignatura a
    ) {

        return new AsignaturaResponse(
            a.getId(),
            a.getNombre(),
            a.getDescripcion(),
            a.getNivel(),
            a.getColor(),
            a.getIcono(),
            a.getActiva()
        );
    }

    private UnidadResponse convertirUnidad(Unidad u) {

        return new UnidadResponse(
            u.getId(),
            u.getAsignatura().getId(),
            u.getTitulo(),
            u.getDescripcion(),
            u.getOrden(),
            u.getEstado()
        );
    }

    private ObjetivoResponse convertirObjetivo(
            ObjetivoAprendizaje o
    ) {

        return new ObjetivoResponse(
            o.getId(),
            o.getUnidad().getId(),
            o.getCodigo(),
            o.getTitulo(),
            o.getDescripcion(),
            o.getEje(),
            o.getReferenciaCurricular(),
            o.getVersionCurricular(),
            o.getActivo()
        );
    }
}
