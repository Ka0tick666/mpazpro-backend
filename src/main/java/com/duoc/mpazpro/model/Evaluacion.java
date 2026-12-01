package com.duoc.mpazpro.model;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "evaluaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objetivo_id", nullable = false)
    private ObjetivoAprendizaje objetivo;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String instrucciones;

    @Builder.Default
    private Integer maxIntentos = 3;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoMaterial estado = EstadoMaterial.BORRADOR;
}
