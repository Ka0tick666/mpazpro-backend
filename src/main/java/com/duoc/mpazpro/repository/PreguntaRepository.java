package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PreguntaRepository
        extends JpaRepository<Pregunta, Long> {

    List<Pregunta> findByActividadIdOrderByOrdenAsc(Long actividadId);

    List<Pregunta> findByEvaluacionIdOrderByOrdenAsc(Long evaluacionId);
}
