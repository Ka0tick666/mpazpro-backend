package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.HistorialRevision;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialRevisionRepository
        extends JpaRepository<HistorialRevision, Long> {

    List<HistorialRevision> findAllByOrderByFechaDescIdDesc();

    List<HistorialRevision>
        findByMaterialIdOrderByFechaDescIdDesc(Long materialId);
}