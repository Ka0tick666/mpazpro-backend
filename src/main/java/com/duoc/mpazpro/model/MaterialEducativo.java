package com.duoc.mpazpro.model;

import com.duoc.mpazpro.model.enums.EstadoMaterial;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "materiales_educativos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialEducativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "objetivo_id", nullable = false)
    private ObjetivoAprendizaje objetivo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisor_id")
    private Usuario revisor;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    @Column(length = 500)
    private String imagenUrl;

    @Column(length = 500)
    private String audioUrl;

    @Column(columnDefinition = "TEXT")
    private String ejemploGuiado;

    @Column(columnDefinition = "TEXT")
    private String instrucciones;

    @Column(length = 500)
    private String origenRecurso;

    @Builder.Default
    private Integer orden = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EstadoMaterial estado = EstadoMaterial.BORRADOR;

    @Column(columnDefinition = "TEXT")
    private String observacionRevision;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaRevision;

    private LocalDateTime fechaPublicacion;
}