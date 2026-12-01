package com.duoc.mpazpro.model;

import com.duoc.mpazpro.model.enums.EstadoInforme;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "informes_pedagogicos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InformePedagogico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignacion_id", nullable = false)
    private Asignacion asignacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "intento_id")
    private IntentoEvaluacion intento;

    @Builder.Default
    private Integer respuestasCorrectas = 0;

    @Builder.Default
    private Integer respuestasIncorrectas = 0;

    @Builder.Default
    private Double rendimiento = 0.0;

    @Column(columnDefinition = "TEXT")
    private String fortalezas;

    @Column(columnDefinition = "TEXT")
    private String contenidosPorReforzar;

    @Column(columnDefinition = "TEXT")
    private String observacionDocente;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoInforme estado = EstadoInforme.GENERADO;

    @Builder.Default
    private LocalDateTime fechaGeneracion = LocalDateTime.now();

    private LocalDateTime fechaValidacion;
}
