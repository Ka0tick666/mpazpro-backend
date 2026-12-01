package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.IntentoEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IntentoEvaluacionRepository
        extends JpaRepository<IntentoEvaluacion, Long> {

    long countByAsignacionIdAndEvaluacionId(
        Long asignacionId,
        Long evaluacionId
    );

    List<IntentoEvaluacion> findByAsignacionIdAndEvaluacionIdOrderByNumeroIntentoDesc(
        Long asignacionId,
        Long evaluacionId
    );

    List<IntentoEvaluacion> findByAsignacionId(
        Long asignacionId
    );
}
