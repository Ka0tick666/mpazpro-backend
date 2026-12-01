package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Unidad;
import com.duoc.mpazpro.model.enums.EstadoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnidadRepository extends JpaRepository<Unidad, Long> {

    List<Unidad> findByAsignaturaIdOrderByOrdenAsc(Long asignaturaId);

    List<Unidad> findByAsignaturaIdAndEstadoOrderByOrdenAsc(
        Long asignaturaId,
        EstadoMaterial estado
    );
}
