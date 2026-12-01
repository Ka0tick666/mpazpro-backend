package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.ContenidoCompletado;
import com.duoc.mpazpro.model.enums.TipoContenido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContenidoCompletadoRepository
        extends JpaRepository<ContenidoCompletado, Long> {

    boolean existsByAsignacionIdAndTipoAndContenidoId(
        Long asignacionId,
        TipoContenido tipo,
        Long contenidoId
    );

    List<ContenidoCompletado> findByAsignacionId(
        Long asignacionId
    );
}
