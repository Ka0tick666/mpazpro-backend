package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.InformePedagogico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InformePedagogicoRepository
        extends JpaRepository<InformePedagogico, Long> {

    List<InformePedagogico> findByAsignacionId(
        Long asignacionId
    );

    Optional<InformePedagogico> findByIntentoId(
        Long intentoId
    );
}
