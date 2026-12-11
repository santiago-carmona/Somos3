package com.somos3.service;

import com.somos3.domain.Usuario;
import com.somos3.exception.NegocioException;
import com.somos3.repository.UsuarioRepository;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
    
    @Transactional
    public void registrarPendiente(String nombre, String correo, String claveTemporal) {
        if (claveTemporal == null || claveTemporal.isBlank()) {
            throw new IllegalArgumentException("La clave temporal es obligatoria.");
        }
        String correoNormalizado = normalizar(correo);
        Usuario usuario = usuarioRepository.findByCorreo(correoNormalizado).orElse(null);

        if (usuario != null && usuario.getTokenActivacion() == null) {
            throw new NegocioException("registro.error.correoExiste");
        }
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setCorreo(correoNormalizado);
            usuario.setRol("CLIENTE");
        }
        usuario.setNombre(nombre.trim());
        usuario.setContrasena(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
        usuario.setTokenActivacion(passwordEncoder.encode(claveTemporal));
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuarioPendiente(String correo, String claveTemporal) {
        return usuarioRepository.findByCorreo(normalizar(correo))
                .filter(u -> u.getTokenActivacion() != null
                        && passwordEncoder.matches(claveTemporal, u.getTokenActivacion()));
    }

    @Transactional
    public void activarCuenta(Integer idUsuario, String contrasena) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new NegocioException("activar.error.enlace"));
        if (usuario.getTokenActivacion() == null) {
            throw new NegocioException("activar.error.yaActiva");
        }
        usuario.setContrasena(passwordEncoder.encode(contrasena));
        usuario.setTokenActivacion(null);
        usuario.setEstado(true);
        usuarioRepository.save(usuario);
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new UsernameNotFoundException("El usuario no fue encontrado"));
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(usuario.getRol())
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}