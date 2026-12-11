package com.somos3.service;

import com.somos3.domain.Usuario;
import com.somos3.exception.NegocioException;
import jakarta.mail.MessagingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
public class RegistroService {

    private static final Logger logger = LoggerFactory.getLogger(RegistroService.class);

    private final CorreoService correoService;
    private final UsuarioService usuarioService;

    @Value("${servidor.http:http://localhost:8080}")
    private String servidor;

    public RegistroService(CorreoService correoService, UsuarioService usuarioService) {
        this.correoService = correoService;
        this.usuarioService = usuarioService;
    }

    public void crearUsuario(String nombre, String correo) {
        String clave = UUID.randomUUID().toString();
        usuarioService.registrarPendiente(nombre, correo, clave);

        String enlace = servidor
                + "/activar?correo=" + URLEncoder.encode(UsuarioService.normalizar(correo), StandardCharsets.UTF_8)
                + "&clave=" + URLEncoder.encode(clave, StandardCharsets.UTF_8);
        String contenido = """
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2>Bienvenida/o a Somos Tres</h2>
                    <p>Gracias por registrarte en nuestra tienda.</p>
                    <p>Para activar tu cuenta y crear tu contraseña, usa el siguiente enlace:</p>
                    <p>
                        <a href="%s"
                           style="background-color: #A96F73; color: white; padding: 12px 20px;
                                  text-decoration: none; border-radius: 4px;">
                            Activar mi cuenta
                        </a>
                    </p>
                    <p>Si no realizaste este registro, puedes ignorar este mensaje.</p>
                    <p>Somos Tres</p>
                </body>
                </html>
                """.formatted(enlace);
        try {
            correoService.enviarCorreoHtml(correo.trim(), "Activación de cuenta - Somos Tres", contenido);
        } catch (MessagingException | MailException ex) {
            logger.error("No se pudo enviar el correo de activación a {}", correo, ex);
            logger.warn("Enlace de activación (no enviado): {}", enlace);
            throw new NegocioException("registro.error.correoNoEnviado");
        }
    }

    public Usuario activar(String correo, String clave) {
        return usuarioService.buscarUsuarioPendiente(correo, clave)
                .orElseThrow(() -> new NegocioException("activar.error.enlace"));
    }

    public void activarCuenta(String correo, String clave, String contrasena) {
        Usuario usuario = activar(correo, clave);
        usuarioService.activarCuenta(usuario.getIdUsuario(), contrasena);
    }
}