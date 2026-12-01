package com.duoc.mpazpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asignaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "docente_id", nullable = false)
    private Usuario docente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objetivo_id", nullable = false)
    private ObjetivoAprendizaje objetivo;

    @Builder.Default
    private LocalDateTime fechaAsignacion = LocalDateTime.now();

    private LocalDateTime disponibleDesde;

    private LocalDateTime disponibleHasta;

    @Builder.Default
    private Integer maxIntentos = 3;

    @Builder.Default
    private Boolean activa = true;
}
