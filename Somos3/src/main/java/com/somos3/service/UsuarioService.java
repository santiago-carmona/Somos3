package com.somos3.service;

import com.somos3.domain.Usuario;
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

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registrar(
            String nombre,
            String correo,
            String contrasena) {
        if (contrasena == null || contrasena.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria.");
        }
        String correoNormalizado =
                correo.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalArgumentException(
                    "Este correo ya está registrado.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setContrasena(
                passwordEncoder.encode(contrasena));
        usuario.setRol("CLIENTE");
        usuario.setEstado(true);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void registrarPendiente(
            String nombre,
            String correo,
            String claveTemporal) {
        if (claveTemporal == null || claveTemporal.isBlank()) {
            throw new IllegalArgumentException(
                    "La clave temporal es obligatoria.");
        }
        String correoNormalizado =
                correo.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalArgumentException(
                    "Este correo ya está registrado.");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setContrasena(
                passwordEncoder.encode(claveTemporal));
        usuario.setRol("CLIENTE");
        usuario.setEstado(false);
        usuarioRepository.save(usuario);
    }
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarUsuarioPendiente(
            String correo,
            String claveTemporal) {
        String correoNormalizado =
                correo.trim().toLowerCase(Locale.ROOT);
        return usuarioRepository.findByCorreo(correoNormalizado)
                .filter(usuario ->
                        !Boolean.TRUE.equals(usuario.getEstado())
                        && passwordEncoder.matches(
                                claveTemporal,
                                usuario.getContrasena()));
    }
    @Transactional
    public void activarCuenta(
            Integer idUsuario,
            String contrasena) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no fue encontrado."));
        if (Boolean.TRUE.equals(usuario.getEstado())) {
            throw new IllegalArgumentException(
                    "Esta cuenta ya se encuentra activa.");
        }
        usuario.setContrasena(
                passwordEncoder.encode(contrasena));
        usuario.setEstado(true);
        usuarioRepository.save(usuario);
    }
    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {
        String correoNormalizado =
                correo.trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository
                .findByCorreo(correoNormalizado)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "El usuario no fue encontrado."));
        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(usuario.getRol())
                .disabled(!Boolean.TRUE.equals(usuario.getEstado()))
                .build();
    }
}