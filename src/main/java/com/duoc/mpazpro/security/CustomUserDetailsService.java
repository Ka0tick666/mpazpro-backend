package com.duoc.mpazpro.security;

import com.duoc.mpazpro.model.Usuario;
import com.duoc.mpazpro.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository
            .findByCorreoIgnoreCase(correo)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Usuario no encontrado"
                )
            );

        return User.builder()
            .username(usuario.getCorreo())
            .password(usuario.getPassword())
            .roles(usuario.getRol().name())
            .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
            .build();
    }
}
