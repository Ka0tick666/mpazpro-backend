package com.duoc.mpazpro.config;

import com.duoc.mpazpro.model.*;
import com.duoc.mpazpro.model.enums.*;
import com.duoc.mpazpro.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Order(100)
@RequiredArgsConstructor
@ConditionalOnProperty(
    name = "app.demo.enabled",
    havingValue = "true"
)
public class ContenidoInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final UnidadRepository unidadRepository;
    private final ObjetivoAprendizajeRepository objetivoRepository;
    private final MaterialEducativoRepository materialRepository;
    private final ActividadRepository actividadRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final PreguntaRepository preguntaRepository;
    private final AlternativaRepository alternativaRepository;

    @Override
    @Transactional
    public void run(String... args) {

        Usuario utp = usuarioRepository
            .findByCorreoIgnoreCase("utp@mpazpro.cl")
            .orElseThrow();

        crearUnidad(
            "Lenguaje",
            "Aprendiendo las vocales",
            "DEMO-LEN-01",
            "Reconocer las vocales",
            "Identificar las vocales en palabras conocidas.",
            "Lectura",
            "Las vocales",
            "Las vocales son A, E, I, O y U. "
                + "Las encontramos en muchas palabras.",
            "La palabra avion comienza con A.",
            new String[][] {
                {"Con que vocal comienza avion?", "A", "E", "O"},
                {"Con que vocal comienza elefante?", "E", "I", "U"},
                {"Con que vocal comienza isla?", "I", "A", "O"},
                {"Con que vocal comienza oso?", "O", "E", "U"},
                {"Con que vocal comienza uva?", "U", "A", "I"},
                {"Que letra es una vocal?", "E", "M", "P"},
                {"Con que vocal comienza abeja?", "A", "O", "I"}
            },
            utp
        );

        crearUnidad(
            "Matematica",
            "Numeros del 1 al 10",
            "DEMO-MAT-01",
            "Reconocer y contar numeros",
            "Contar elementos y reconocer numeros del 1 al 10.",
            "Numeros y operaciones",
            "Aprendamos a contar",
            "Los numeros nos permiten saber cuantos elementos hay. "
                + "Podemos contar del 1 al 10.",
            "Si tienes dos lapices y agregas uno, tienes tres.",
            new String[][] {
                {"Que numero viene despues del 2?", "3", "1", "5"},
                {"Que numero viene antes del 5?", "4", "6", "8"},
                {"Cuanto es 2 mas 1?", "3", "2", "4"},
                {"Que numero es mayor?", "9", "2", "4"},
                {"Que numero viene despues del 7?", "8", "6", "5"},
                {"Cuanto es 3 mas 2?", "5", "4", "6"},
                {"Que numero viene antes del 10?", "9", "8", "7"}
            },
            utp
        );

        crearUnidad(
            "Ciencias",
            "Los seres vivos",
            "DEMO-CIE-01",
            "Identificar seres vivos",
            "Distinguir seres vivos de elementos sin vida.",
            "Ciencias de la vida",
            "Conociendo los seres vivos",
            "Los seres vivos nacen, crecen y necesitan recursos "
                + "para vivir. Las plantas y los animales son seres vivos.",
            "Un arbol crece y necesita agua. Una piedra no crece.",
            new String[][] {
                {"Cual es un ser vivo?", "Perro", "Piedra", "Mesa"},
                {"Que necesita una planta?", "Agua", "Plastico", "Vidrio"},
                {"Cual es un elemento sin vida?", "Piedra", "Gato", "Arbol"},
                {"Cual de estos puede crecer?", "Flor", "Silla", "Lapiz"},
                {"Cual es un animal?", "Conejo", "Roca", "Cuaderno"},
                {"Que necesita un animal para vivir?", "Agua", "Juguetes", "Pintura"},
                {"Cual es una planta?", "Girasol", "Pelota", "Zapato"}
            },
            utp
        );

        crearUnidad(
            "Historia",
            "Mi familia y mi comunidad",
            "DEMO-HIS-01",
            "Reconocer la comunidad",
            "Identificar personas, espacios y normas de convivencia.",
            "Formacion ciudadana",
            "Vivimos en comunidad",
            "Las personas viven en diferentes familias y comunidades. "
                + "Podemos colaborar y respetar a los demas.",
            "En la escuela compartimos materiales y respetamos los turnos.",
            new String[][] {
                {"Donde vamos a aprender?", "Escuela", "Estacionamiento", "Garaje"},
                {"Como debemos tratar a los demas?", "Con respeto", "Con gritos", "Con burlas"},
                {"Quien ayuda a cuidar nuestra salud?", "Medico", "Panadero", "Pintor"},
                {"Que hacemos al esperar nuestro turno?", "Esperar", "Empujar", "Gritar"},
                {"Donde podemos leer libros?", "Biblioteca", "Garaje", "Estacionamiento"},
                {"Como cuidamos nuestra comunidad?", "Recogiendo basura", "Ensuciando", "Rompiendo objetos"},
                {"Que podemos hacer con nuestros companeros?", "Colaborar", "Burlarnos", "Empujarlos"}
            },
            utp
        );

        System.out.println(
            "Contenido educativo de demostracion preparado."
        );
    }

    private void crearUnidad(
            String nombreAsignatura,
            String tituloUnidad,
            String codigo,
            String tituloObjetivo,
            String descripcionObjetivo,
            String eje,
            String tituloMaterial,
            String contenido,
            String ejemplo,
            String[][] preguntas,
            Usuario utp
    ) {

        Asignatura asignatura = asignaturaRepository
            .findAll()
            .stream()
            .filter(a ->
                a.getNombre().startsWith(nombreAsignatura)
            )
            .findFirst()
            .orElseThrow(() ->
                new IllegalStateException(
                    "Asignatura no encontrada: "
                        + nombreAsignatura
                )
            );

        boolean existe = unidadRepository
            .findByAsignaturaIdOrderByOrdenAsc(
                asignatura.getId()
            )
            .stream()
            .anyMatch(u ->
                u.getTitulo().equals(tituloUnidad)
            );

        if (existe) {
            return;
        }

        Unidad unidad = unidadRepository.save(
            Unidad.builder()
                .asignatura(asignatura)
                .titulo(tituloUnidad)
                .descripcion(descripcionObjetivo)
                .orden(1)
                .estado(EstadoMaterial.PUBLICADO)
                .build()
        );

        ObjetivoAprendizaje objetivo =
            objetivoRepository.save(
                ObjetivoAprendizaje.builder()
                    .unidad(unidad)
                    .codigo(codigo)
                    .titulo(tituloObjetivo)
                    .descripcion(descripcionObjetivo)
                    .eje(eje)
                    .referenciaCurricular(
                        "Objetivo de demostracion no oficial"
                    )
                    .versionCurricular("DEMO-1.0")
                    .activo(true)
                    .build()
            );

        materialRepository.save(
            MaterialEducativo.builder()
                .objetivo(objetivo)
                .autor(utp)
                .revisor(utp)
                .titulo(tituloMaterial)
                .contenido(contenido)
                .ejemploGuiado(ejemplo)
                .instrucciones(
                    "Lee el contenido y realiza las actividades."
                )
                .origenRecurso(
                    "Contenido original de demostracion MpazPro"
                )
                .orden(1)
                .estado(EstadoMaterial.PUBLICADO)
                .fechaRevision(LocalDateTime.now())
                .fechaPublicacion(LocalDateTime.now())
                .build()
        );

        Actividad practica = actividadRepository.save(
            Actividad.builder()
                .objetivo(objetivo)
                .titulo("Vamos a practicar")
                .instrucciones(
                    "Selecciona la alternativa correcta."
                )
                .tipo(TipoActividad.PRACTICA)
                .dificultad(1)
                .orden(1)
                .estado(EstadoMaterial.PUBLICADO)
                .build()
        );

        Actividad desafio = actividadRepository.save(
            Actividad.builder()
                .objetivo(objetivo)
                .titulo("Tu desafio")
                .instrucciones(
                    "Responde correctamente para continuar."
                )
                .tipo(TipoActividad.DESAFIO)
                .dificultad(2)
                .orden(2)
                .estado(EstadoMaterial.PUBLICADO)
                .build()
        );

        Evaluacion evaluacion = evaluacionRepository.save(
            Evaluacion.builder()
                .objetivo(objetivo)
                .titulo("Evaluacion final")
                .instrucciones(
                    "Lee cada pregunta y elige una respuesta."
                )
                .maxIntentos(3)
                .estado(EstadoMaterial.PUBLICADO)
                .build()
        );

        crearPregunta(
            practica, null, preguntas[0], 1
        );

        crearPregunta(
            practica, null, preguntas[1], 2
        );

        crearPregunta(
            desafio, null, preguntas[2], 1
        );

        crearPregunta(
            desafio, null, preguntas[3], 2
        );

        crearPregunta(
            null, evaluacion, preguntas[4], 1
        );

        crearPregunta(
            null, evaluacion, preguntas[5], 2
        );

        crearPregunta(
            null, evaluacion, preguntas[6], 3
        );
    }

    private void crearPregunta(
            Actividad actividad,
            Evaluacion evaluacion,
            String[] datos,
            int orden
    ) {

        Pregunta pregunta = preguntaRepository.save(
            Pregunta.builder()
                .actividad(actividad)
                .evaluacion(evaluacion)
                .enunciado(datos[0])
                .explicacion(
                    "La respuesta correcta es: " + datos[1]
                )
                .puntaje(1)
                .orden(orden)
                .build()
        );

        java.util.List<String> opciones =
            new java.util.ArrayList<>(
                java.util.List.of(
                    datos[1],
                    datos[2],
                    datos[3]
                )
            );

        java.util.Collections.shuffle(opciones);

        for (int i = 0; i < opciones.size(); i++) {

            alternativaRepository.save(
                Alternativa.builder()
                    .pregunta(pregunta)
                    .texto(opciones.get(i))
                    .correcta(
                        opciones.get(i).equals(datos[1])
                    )
                    .orden(i + 1)
                    .build()
            );
        }
    }
}
