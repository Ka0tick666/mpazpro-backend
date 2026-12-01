package com.duoc.mpazpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "intentos_evaluacion",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "asignacion_id",
            "evaluacion_id",
            "numero_intento"
        }
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntentoEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignacion_id", nullable = false)
    private Asignacion asignacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evaluacion_id", nullable = false)
    private Evaluacion evaluacion;

    @Column(name = "numero_intento", nullable = false)
    private Integer numeroIntento;

    @Builder.Default
    private Integer puntajeObtenido = 0;

    @Builder.Default
    private Integer puntajeTotal = 0;

    @Builder.Default
    private Boolean finalizado = false;

    @Builder.Default
    private LocalDateTime fechaInicio = LocalDateTime.now();

    private LocalDateTime fechaFinalizacion;
}
