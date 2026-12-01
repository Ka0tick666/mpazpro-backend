package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.MaterialResponse;
import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import com.duoc.mpazpro.repository.MaterialEducativoRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EstudianteContenidoService {

    private final AsignacionService asignacionService;
    private final MaterialEducativoRepository materialRepository;

    public List<MaterialResponse> listarMateriales(
            Long asignacionId,
            String correo
    ) {

        Asignacion asignacion = asignacionService
            .verificarAccesoEstudiante(
                asignacionId,
                correo
            );

        return materialRepository
            .findByObjetivoIdAndEstadoOrderByOrdenAsc(
                asignacion.getObjetivo().getId(),
                EstadoMaterial.PUBLICADO
            )
            .stream()
            .map(this::convertir)
            .toList();
    }

    private MaterialResponse convertir(MaterialEducativo m) {

        return new MaterialResponse(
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
            null,
            m.getFechaPublicacion()
        );
    }
}
