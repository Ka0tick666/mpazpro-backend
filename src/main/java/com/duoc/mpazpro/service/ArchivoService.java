package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.response.ArchivoResponse;
import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.*;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ArchivoService {

    private final ArchivoRecursoRepository archivoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PermisoArchivoService permisoArchivoService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final Map<String, String> TIPOS =
        Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "audio/mpeg", ".mp3",
            "audio/wav", ".wav",
            "audio/x-wav", ".wav",
            "audio/mp4", ".m4a",
            "application/pdf", ".pdf"
        );

    @Transactional
    public ArchivoResponse guardar(
            MultipartFile archivo,
            String correo
    ) {

        Usuario usuario = buscarUsuario(correo);

        if (usuario.getRol() != Rol.DOCENTE
                && usuario.getRol() != Rol.UTP) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes permisos para cargar archivos"
            );
        }

        if (archivo.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El archivo esta vacio"
            );
        }

        if (archivo.getSize() > 20L * 1024 * 1024) {

            throw new ResponseStatusException(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "El archivo supera los 20 MB"
            );
        }

        String tipo = archivo.getContentType();

        if (tipo == null || !TIPOS.containsKey(tipo)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Formato de archivo no permitido"
            );
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            nombreOriginal = "recurso" + TIPOS.get(tipo);
        }

        nombreOriginal = nombreOriginal.replace('\\', '/');
        nombreOriginal = nombreOriginal.substring(
            nombreOriginal.lastIndexOf('/') + 1
        );

        if (nombreOriginal.length() > 255) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Nombre de archivo demasiado largo"
            );
        }

        String nombreArchivo =
            UUID.randomUUID() + TIPOS.get(tipo);

        Path directorio = obtenerDirectorio();
        Path destino = directorio.resolve(nombreArchivo);

        try {

            Files.createDirectories(directorio);

            try (var entrada = archivo.getInputStream()) {
                Files.copy(entrada, destino);
            }

            ArchivoRecurso recurso = ArchivoRecurso.builder()
                .nombreOriginal(nombreOriginal)
                .nombreArchivo(nombreArchivo)
                .tipo(tipo)
                .tamano(archivo.getSize())
                .autor(usuario)
                .build();

            archivoRepository.saveAndFlush(recurso);

            return new ArchivoResponse(
                nombreOriginal,
                nombreArchivo,
                "/api/archivos/" + nombreArchivo,
                tipo,
                archivo.getSize()
            );

        } catch (IOException | RuntimeException e) {

            try {
                Files.deleteIfExists(destino);
            } catch (IOException ignored) {
            }

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo guardar el archivo"
            );
        }
    }

    @Transactional(readOnly = true)
    public Descarga obtener(
            String nombreArchivo,
            String correo
    ) {

        Usuario usuario = buscarUsuario(correo);

        ArchivoRecurso archivo = archivoRepository
            .findByNombreArchivo(nombreArchivo)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Archivo no encontrado"
                )
            );

        boolean autorizado = permisoArchivoService.puedeDescargar(usuario, archivo);

        if (!autorizado) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No tienes acceso a este archivo"
            );
        }

        try {

            Path directorio = obtenerDirectorio();

            Path ruta = directorio
                .resolve(nombreArchivo)
                .normalize();

            if (!ruta.startsWith(directorio)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ruta invalida"
                );
            }

            Resource recurso =
                new UrlResource(ruta.toUri());

            if (!recurso.exists() || !recurso.isReadable()) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Archivo no disponible"
                );
            }

            return new Descarga(
                recurso,
                archivo.getTipo(),
                archivo.getNombreOriginal()
            );

        } catch (IOException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo leer el archivo"
            );
        }
    }

    private Path obtenerDirectorio() {

        return Paths.get(uploadDir)
            .toAbsolutePath()
            .normalize();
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

    public record Descarga(
        Resource recurso,
        String tipo,
        String nombreOriginal
    ) {}
}

