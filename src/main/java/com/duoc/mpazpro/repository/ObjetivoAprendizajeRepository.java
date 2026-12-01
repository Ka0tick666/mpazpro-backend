package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.ObjetivoAprendizaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObjetivoAprendizajeRepository
        extends JpaRepository<ObjetivoAprendizaje, Long> {

    List<ObjetivoAprendizaje> findByUnidadId(Long unidadId);

    List<ObjetivoAprendizaje> findByUnidadIdAndActivoTrue(Long unidadId);
}
