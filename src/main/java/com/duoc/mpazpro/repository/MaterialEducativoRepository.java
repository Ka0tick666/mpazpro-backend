package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.MaterialEducativo;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialEducativoRepository
        extends JpaRepository<MaterialEducativo, Long> {

    List<MaterialEducativo> findByObjetivoIdOrderByOrdenAsc(
        Long objetivoId
    );

    List<MaterialEducativo> findByAutorId(Long autorId);

    List<MaterialEducativo> findByEstado(
        EstadoMaterial estado
    );

    List<MaterialEducativo> findByObjetivoIdAndEstadoOrderByOrdenAsc(
        Long objetivoId,
        EstadoMaterial estado
    );

    List<MaterialEducativo> findByImagenUrlOrAudioUrl(
        String imagenUrl,
        String audioUrl
    );
}
