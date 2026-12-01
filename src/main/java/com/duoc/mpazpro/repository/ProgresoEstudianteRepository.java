package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.ProgresoEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProgresoEstudianteRepository
        extends JpaRepository<ProgresoEstudiante, Long> {

    Optional<ProgresoEstudiante> findByAsignacionId(Long asignacionId);
}
