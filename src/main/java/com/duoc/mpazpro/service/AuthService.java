package com.duoc.mpazpro.service;

import com.duoc.mpazpro.dto.request.LoginRequest;
import com.duoc.mpazpro.dto.response.LoginResponse;
import com.duoc.mpazpro.dto.response.UsuarioResponse;
import com.duoc.mpazpro.model.Usuario;
import com.duoc.mpazpro.repository.UsuarioRepository;
import com.duoc.mpazpro.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.correo().trim(),
                    request.password()
                )
            );

        UserDetails userDetails =
            (UserDetails) authentication.getPrincipal();

        Usuario usuario = buscarUsuario(
            userDetails.getUsername()
        );

        String token = jwtService.generarToken(userDetails);

        return new LoginResponse(
            token,
            "Bearer",
            convertirUsuario(usuario)
        );
    }

    public UsuarioResponse obtenerPerfil(String correo) {
        return convertirUsuario(buscarUsuario(correo));
    }

    private Usuario buscarUsuario(String correo) {

        return usuarioRepository
            .findByCorreoIgnoreCase(correo)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
                )
            );
    }

    private UsuarioResponse convertirUsuario(Usuario usuario) {

        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNombre(),
            usuario.getApellido(),
            usuario.getCorreo(),
            usuario.getRol(),
            usuario.getActivo()
        );
    }
}
