package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.HistorialRevisionResponse;
import com.duoc.mpazpro.model.HistorialRevision;
import com.duoc.mpazpro.repository.HistorialRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistorialRevisionService {

    private final HistorialRevisionRepository repository;

    public List<HistorialRevisionResponse> listar() {

        return repository.findAllByOrderByFechaDescIdDesc()
            .stream()
            .map(this::convertir)
            .toList();
    }

    public List<HistorialRevisionResponse> listarPorMaterial(
            Long materialId
    ) {

        return repository
            .findByMaterialIdOrderByFechaDescIdDesc(materialId)
            .stream()
            .map(this::convertir)
            .toList();
    }

    private HistorialRevisionResponse convertir(
            HistorialRevision historial
    ) {

        var usuario = historial.getUsuario();
        var material = historial.getMaterial();

        return new HistorialRevisionResponse(
            historial.getId(),
            material.getId(),
            material.getTitulo(),
            usuario.getId(),
            usuario.getNombre() + " " + usuario.getApellido(),
            usuario.getRol(),
            historial.getEstadoAnterior(),
            historial.getEstadoNuevo(),
            historial.getObservacion(),
            historial.getFecha()
        );
    }
}