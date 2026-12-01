package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Asignatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignaturaRepository extends JpaRepository<Asignatura, Long> {

    List<Asignatura> findByActivaTrueOrderByIdAsc();
}
