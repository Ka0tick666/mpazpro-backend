package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.RespuestaEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RespuestaEstudianteRepository
        extends JpaRepository<RespuestaEstudiante, Long> {

    List<RespuestaEstudiante> findByIntentoId(Long intentoId);
}
