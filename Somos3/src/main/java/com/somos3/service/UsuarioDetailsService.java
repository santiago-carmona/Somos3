package com.somos3.service;

import com.somos3.domain.Usuario;
import com.somos3.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "No se encontró un usuario con ese correo."
                        )
                );

        String rol = usuario.getRol();
        if (!"ADMIN".equals(rol) && !"CLIENTE".equals(rol)) {
            throw new UsernameNotFoundException(
                    "El usuario no tiene un rol válido."
            );
        }

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(rol)
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}