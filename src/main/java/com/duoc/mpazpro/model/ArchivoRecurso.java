package com.duoc.mpazpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "archivos_recursos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArchivoRecurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String nombreOriginal;

    @Column(nullable = false, unique = true, length = 255)
    private String nombreArchivo;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(nullable = false)
    private Long tamano;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Builder.Default
    private LocalDateTime fechaCarga = LocalDateTime.now();
}
