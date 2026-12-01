package com.duoc.mpazpro.model;

import com.duoc.mpazpro.model.enums.TipoContenido;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "contenidos_completados",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "asignacion_id",
            "tipo",
            "contenido_id"
        }
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenidoCompletado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignacion_id", nullable = false)
    private Asignacion asignacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoContenido tipo;

    @Column(name = "contenido_id", nullable = false)
    private Long contenidoId;

    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();
}
