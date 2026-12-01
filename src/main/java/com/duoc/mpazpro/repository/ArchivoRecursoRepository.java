package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.ArchivoRecurso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArchivoRecursoRepository
        extends JpaRepository<ArchivoRecurso, Long> {

    Optional<ArchivoRecurso> findByNombreArchivo(
        String nombreArchivo
    );
}
