package com.duoc.mpazpro.config;

import com.duoc.mpazpro.model.Asignatura;
import com.duoc.mpazpro.repository.AsignaturaRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@org.springframework.core.annotation.Order(2)
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    name = "app.demo.enabled",
    havingValue = "true"
)
public class CurriculoInitializer implements CommandLineRunner {

    private final AsignaturaRepository asignaturaRepository;

    @Override
    public void run(String... args) {

        if (asignaturaRepository.count() > 0) {
            return;
        }

        crearAsignatura(
            "Lenguaje y Comunicacion",
            "Lectura, escritura y comunicacion oral.",
            "#315B9D",
            "book"
        );

        crearAsignatura(
            "Matematica",
            "Numeros, conteo y razonamiento matematico.",
            "#347A50",
            "calculator"
        );

        crearAsignatura(
            "Ciencias Naturales",
            "Exploracion de los seres vivos y su entorno.",
            "#996515",
            "science"
        );

        crearAsignatura(
            "Historia, Geografia y Ciencias Sociales",
            "Familia, comunidad y entorno social.",
            "#7653A6",
            "globe"
        );

        System.out.println(
            "Asignaturas iniciales creadas."
        );
    }

    private void crearAsignatura(
            String nombre,
            String descripcion,
            String color,
            String icono
    ) {

        asignaturaRepository.save(
            Asignatura.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .nivel("Primero basico")
                .color(color)
                .icono(icono)
                .activa(true)
                .build()
        );
    }
}

