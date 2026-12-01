package com.duoc.mpazpro.config;

import com.duoc.mpazpro.model.Usuario;
import com.duoc.mpazpro.model.enums.Rol;
import com.duoc.mpazpro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@org.springframework.core.annotation.Order(1)
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    name = "app.demo.enabled",
    havingValue = "true"
)
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.password}")
    private String demoPassword;

    @Override
    public void run(String... args) {

        if (demoPassword == null || demoPassword.length() < 8) {
            throw new IllegalStateException(
                "Configura DEMO_PASSWORD con al menos 8 caracteres"
            );
        }

        crearUsuario(
            "Lucas",
            "Gonzalez",
            "estudiante@mpazpro.cl",
            Rol.ESTUDIANTE
        );

        crearUsuario(
            "Camila",
            "Soto",
            "docente@mpazpro.cl",
            Rol.DOCENTE
        );

        crearUsuario(
            "Andrea",
            "Munoz",
            "utp@mpazpro.cl",
            Rol.UTP
        );

        System.out.println(
            "Usuarios de demostracion verificados."
        );
    }

    private void crearUsuario(
            String nombre,
            String apellido,
            String correo,
            Rol rol
    ) {

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            return;
        }

        Usuario usuario = Usuario.builder()
            .nombre(nombre)
            .apellido(apellido)
            .correo(correo)
            .password(passwordEncoder.encode(demoPassword))
            .rol(rol)
            .activo(true)
            .build();

        usuarioRepository.save(usuario);
    }
}

