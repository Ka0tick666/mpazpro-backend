package com.duoc.mpazpro.repository;

import com.duoc.mpazpro.model.Alternativa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlternativaRepository
        extends JpaRepository<Alternativa, Long> {

    List<Alternativa> findByPreguntaIdOrderByOrdenAsc(Long preguntaId);
}
