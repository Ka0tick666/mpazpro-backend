package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Evaluacion;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluacionRepository
        extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findByObjetivoId(Long objetivoId);

    List<Evaluacion> findByObjetivoIdAndEstado(
        Long objetivoId,
        EstadoMaterial estado
    );
}
