package com.duoc.mpazpro.model;

import com.duoc.mpazpro.model.enums.*;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "actividades")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Actividad {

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoActividad tipo;

    @Builder.Default
    private Integer dificultad = 1;

    @Builder.Default
    private Integer orden = 1;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoMaterial estado = EstadoMaterial.BORRADOR;
}
