package com.duoc.mpazpro.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "objetivos_aprendizaje")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjetivoAprendizaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;

    @Column(nullable = false, length = 50)
    private String codigo;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 150)
    private String eje;

    @Column(length = 500)
    private String referenciaCurricular;

    @Column(length = 100)
    private String versionCurricular;

    @Builder.Default
    private Boolean activo = true;
}