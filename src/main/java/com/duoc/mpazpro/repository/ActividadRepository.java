package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Actividad;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActividadRepository
        extends JpaRepository<Actividad, Long> {

    List<Actividad> findByObjetivoIdOrderByOrdenAsc(Long objetivoId);

    List<Actividad> findByObjetivoIdAndEstadoOrderByOrdenAsc(
        Long objetivoId,
        EstadoMaterial estado
    );
}
