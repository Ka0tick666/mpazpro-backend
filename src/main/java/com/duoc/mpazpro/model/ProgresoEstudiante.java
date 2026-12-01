package com.duoc.mpazpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "progreso_estudiantes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgresoEstudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "asignacion_id",
        nullable = false,
        unique = true
    )
    private Asignacion asignacion;

    @Builder.Default
    private Integer materialesRevisados = 0;

    @Builder.Default
    private Integer actividadesCompletadas = 0;

    @Builder.Default
    private Integer desafiosCompletados = 0;

    @Builder.Default
    private Boolean evaluacionCompletada = false;

    @Builder.Default
    private Double porcentaje = 0.0;

    @Builder.Default
    private LocalDateTime ultimaActualizacion = LocalDateTime.now();
}
