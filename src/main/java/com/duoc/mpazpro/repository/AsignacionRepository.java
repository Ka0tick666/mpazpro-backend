package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface AsignacionRepository
        extends JpaRepository<Asignacion, Long> {

    List<Asignacion> findByDocenteIdAndActivaTrue(Long docenteId);

    List<Asignacion> findByEstudianteIdAndActivaTrue(Long estudianteId);

    boolean existsByEstudianteIdAndObjetivoIdAndActivaTrue(
        Long estudianteId,
        Long objetivoId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Asignacion a WHERE a.id = :id")
    Optional<Asignacion> buscarParaActualizar(
        @Param("id") Long id
    );
}
