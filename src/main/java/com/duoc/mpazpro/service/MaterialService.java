package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.*;
import com.duoc.mpazpro.dto.response.MaterialResponse;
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
public class MaterialService {

    private final MaterialEducativoRepository materialRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final UsuarioRepository usuarioRepository;
    private final HistorialRevisionRepository historialRepository;

    public MaterialResponse crear(
            MaterialRequest request,
            String correo
    ) {

        Usuario autor = buscarUsuario(correo);

        verificarEditor(autor);

        MaterialEducativo material = new MaterialEducativo();

        material.setAutor(autor);
        material.setEstado(EstadoMaterial.BORRADOR);
        material.setFechaCreacion(LocalDateTime.now());

        aplicarDatos(material, request);

        return convertir(materialRepository.save(material));
    }

    public MaterialResponse actualizar(
            Long id,
            MaterialRequest request,
            String correo
    ) {

        Usuario usuario = buscarUsuario(correo);
        MaterialEducativo material = buscarMaterial(id);

        verificarEditor(usuario);
        verificarPropietario(material, usuario);

        if (material.getEstado() != EstadoMaterial.BORRADOR
                && material.getEstado() != EstadoMaterial.RECHAZADO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Solo se pueden editar borradores o materiales rechazados"
            );
        }

        EstadoMaterial anterior = material.getEstado();

        aplicarDatos(material, request);

        material.setEstado(EstadoMaterial.BORRADOR);
        material.setRevisor(null);
        material.setFechaRevision(null);
        material.setFechaPublicacion(null);
        material.setObservacionRevision(null);

        materialRepository.save(material);

        registrarHistorial(
            material,
            usuario,
            anterior,
            EstadoMaterial.BORRADOR,
            "Material actualizado"
        );

        return convertir(material);
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> listarPropios(String correo) {

        Usuario usuario = buscarUsuario(correo);

        verificarEditor(usuario);

        return materialRepository.findByAutorId(usuario.getId())
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> listarTodos() {

        return materialRepository.findAll()
            .stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> listarPendientes() {

        return materialRepository
            .findByEstado(EstadoMaterial.EN_REVISION)
            .stream()
            .map(this::convertir)
            .toList();
    }

    public MaterialResponse enviarRevision(
            Long id,
            String correo
    ) {

        Usuario usuario = buscarUsuario(correo);
        MaterialEducativo material = buscarMaterial(id);

        verificarEditor(usuario);
        verificarPropietario(material, usuario);

        EstadoMaterial anterior = material.getEstado();

        if (anterior != EstadoMaterial.BORRADOR
                && anterior != EstadoMaterial.RECHAZADO) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El material no puede enviarse a revision"
            );
        }

        material.setEstado(EstadoMaterial.EN_REVISION);
        materialRepository.save(material);

        registrarHistorial(
            material,
            usuario,
            anterior,
            EstadoMaterial.EN_REVISION,
            "Enviado a revision"
        );

        return convertir(material);
    }

    public MaterialResponse revisar(
            Long id,
            RevisionMaterialRequest request,
            String correo
    ) {

        Usuario utp = buscarUsuario(correo);

        if (utp.getRol() != Rol.UTP) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Solo UTP puede revisar material"
            );
        }

        MaterialEducativo material = buscarMaterial(id);

        EstadoMaterial anterior = material.getEstado();
        EstadoMaterial nuevo = request.estado();

        if (anterior == nuevo) {
            return convertir(material);
        }

        boolean permitido = switch (nuevo) {

            case AUTORIZADO, RECHAZADO ->
                anterior == EstadoMaterial.EN_REVISION;

            case PUBLICADO ->
                anterior == EstadoMaterial.AUTORIZADO;

            case DESHABILITADO ->
                anterior == EstadoMaterial.PUBLICADO
                || anterior == EstadoMaterial.AUTORIZADO;

            case BORRADOR ->
                anterior == EstadoMaterial.DESHABILITADO;

            default -> false;
        };

        if (!permitido) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede cambiar el material de " + anterior + " a " + nuevo
            );
        }

        if (nuevo == EstadoMaterial.RECHAZADO
                && (request.observacion() == null
                || request.observacion().isBlank())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes ingresar una observacion"
            );
        }

        material.setEstado(nuevo);
        material.setRevisor(utp);
        material.setFechaRevision(LocalDateTime.now());
        material.setObservacionRevision(request.observacion());

        if (nuevo == EstadoMaterial.PUBLICADO) {
            material.setFechaPublicacion(LocalDateTime.now());
        }

        materialRepository.save(material);

        registrarHistorial(
            material,
            utp,
            anterior,
            nuevo,
            request.observacion()
        );

        return convertir(material);
    }

    private void aplicarDatos(
            MaterialEducativo material,
            MaterialRequest request
    ) {

        ObjetivoAprendizaje objetivo = objetivoRepository
            .findById(request.objetivoId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Objetivo no encontrado"
                )
            );

        if (!Boolean.TRUE.equals(objetivo.getActivo())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El objetivo esta desactivado"
            );
        }

        material.setObjetivo(objetivo);
        material.setTitulo(request.titulo());
        material.setContenido(request.contenido());
        material.setImagenUrl(request.imagenUrl());
        material.setAudioUrl(request.audioUrl());
        material.setEjemploGuiado(request.ejemploGuiado());
        material.setInstrucciones(request.instrucciones());
        material.setOrigenRecurso(request.origenRecurso());
        material.setOrden(request.orden());
    }

    private void verificarEditor(Usuario usuario) {

        if (usuario.getRol() != Rol.DOCENTE
                && usuario.getRol() != Rol.UTP) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos para gestionar material"
            );
        }
    }

    private void verificarPropietario(
            MaterialEducativo material,
            Usuario usuario
    ) {

        if (usuario.getRol() != Rol.UTP
                && !material.getAutor().getId()
                    .equals(usuario.getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos sobre este material"
            );
        }
    }

    private void registrarHistorial(
            MaterialEducativo material,
            Usuario usuario,
            EstadoMaterial anterior,
            EstadoMaterial nuevo,
            String observacion
    ) {

        historialRepository.save(
            HistorialRevision.builder()
                .material(material)
                .usuario(usuario)
                .estadoAnterior(anterior)
                .estadoNuevo(nuevo)
                .observacion(observacion)
                .fecha(LocalDateTime.now())
                .build()
        );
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

    private MaterialEducativo buscarMaterial(Long id) {

        return materialRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Material no encontrado"
                )
            );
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
            m.getObservacionRevision(),
            m.getFechaCreacion(),
            m.getFechaRevision(),
            m.getFechaPublicacion()
        );
    }
}
