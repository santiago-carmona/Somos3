package com.somos3.service;

import com.somos3.domain.Usuario;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RegistroService {

    private final CorreoService correoService;
    private final UsuarioService usuarioService;

    @Value("${servidor.http}")
    private String servidor;

    public RegistroService(
            CorreoService correoService,
            UsuarioService usuarioService) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
    }
    public void crearUsuario(String nombre, String correo)
            throws jakarta.mail.MessagingException {
        String clave = UUID.randomUUID().toString();
        usuarioService.registrarPendiente(
                nombre,
                correo,
                clave);
        String correoUrl = URLEncoder.encode(
                correo,
                StandardCharsets.UTF_8);
        String claveUrl = URLEncoder.encode(
                clave,
                StandardCharsets.UTF_8);
        String enlace = servidor
                + "/activar?correo=" + correoUrl
                + "&clave=" + claveUrl;
        String contenido = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Bienvenido a Somos3</h2>
                    <p>Gracias por registrarte en nuestra tienda.</p>
                    <p>Para activar tu cuenta, ve al siguiente enlace:</p>
                    <p>
                        <a href="%s"
                           style="background-color: #222;
                                  color: white;
                                  padding: 12px 20px;
                                  text-decoration: none;
                                  border-radius: 5px;">
                            Activar mi cuenta
                        </a>
                    </p>
                    <p>Si no realizaste este registro,
                       puedes ignorar este mensaje.</p>
                    <p>Somos3</p>
                </body>
                </html>
                """.formatted(enlace);
        correoService.enviarCorreoHtml(
                correo,
                "Activación de cuenta - Somos3",
                contenido);
    }
    public Usuario activar(String correo, String clave) {
        return usuarioService.buscarUsuarioPendiente(correo, clave)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El enlace de activación no es válido."));
    }
    public void activarCuenta(
            String correo,
            String clave,
            String contrasena) {
        Usuario usuario = activar(correo, clave);
        usuarioService.activarCuenta(
                usuario.getIdUsuario(),
                contrasena);
    }
}