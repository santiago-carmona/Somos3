package com.somos3.controller;

import com.somos3.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthController.class);

    private final RegistroService registroService;

    public AuthController(RegistroService registroService) {
        this.registroService = registroService;
    }

    public static class RegistroForm {

        @NotBlank(message = "Ingrese su nombre")
        @Size(max = 100)
        private String nombre;

        @NotBlank(message = "Ingrese su correo")
        @Email(message = "Correo no válido")
        @Size(max = 150)
        private String correo;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String correo) {
            this.correo = correo;
        }
    }

    public static class ActivacionForm {

        @NotBlank(message = "Ingrese una contraseña")
        @Size(min = 8, max = 72,
                message = "Use entre 8 y 72 caracteres")
        private String contrasena;

        @NotBlank(message = "Confirme su contraseña")
        private String confirmarContrasena;

        public String getContrasena() {
            return contrasena;
        }

        public void setContrasena(String contrasena) {
            this.contrasena = contrasena;
        }

        public String getConfirmarContrasena() {
            return confirmarContrasena;
        }

        public void setConfirmarContrasena(String confirmarContrasena) {
            this.confirmarContrasena = confirmarContrasena;
        }
    }
    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute(
                "registroForm",
                new RegistroForm());
        return "auth/registro";
    }
    @PostMapping("/registro")
    public String registrar(
            @Valid @ModelAttribute("registroForm") RegistroForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "auth/registro";
        }
        try {
            registroService.crearUsuario(
                    form.getNombre(),
                    form.getCorreo());
            redirect.addFlashAttribute(
                    "mensaje",
                    "Se envió un correo de activación a "
                    + form.getCorreo()
                    + ". Revise su bandeja de entrada.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/registro";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute(
                    "error",
                    "No se pudo registrar el usuario. "
                    + "Verifique si el correo ya existe.");
            return "auth/registro";
        } catch (MailException | MessagingException ex) {
            logger.error(
                    "Error al enviar el correo de activación",
                    ex);
            model.addAttribute(
                    "error",
                    "El usuario quedó pendiente de activación, "
                    + "pero no se pudo enviar el correo. "
                    + "Contacte al administrador.");
            return "auth/registro";
        }
    }
    
    @GetMapping("/activar")
    public String mostrarActivacion(
            @RequestParam String correo,
            @RequestParam String clave,
            Model model) {
        try {
            registroService.activar(correo, clave);
            model.addAttribute("correo", correo);
            model.addAttribute("clave", clave);
            model.addAttribute(
                    "activacionForm",
                    new ActivacionForm());
            return "auth/activar";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensaje", ex.getMessage());
            return "auth/activacion-error";
        }
    }
    @PostMapping("/activar")
    public String activar(
            @RequestParam String correo,
            @RequestParam String clave,
            @Valid @ModelAttribute("activacionForm")
                    ActivacionForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (form.getContrasena() != null
                && !form.getContrasena().equals(
                        form.getConfirmarContrasena())) {
            result.rejectValue(
                    "confirmarContrasena",
                    "error.confirmacion",
                    "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            model.addAttribute("correo", correo);
            model.addAttribute("clave", clave);
            return "auth/activar";
        }
        try {
            registroService.activarCuenta(
                    correo,
                    clave,
                    form.getContrasena());
            redirect.addFlashAttribute(
                    "mensaje",
                    "Tu cuenta fue activada correctamente. "
                    + "Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensaje", ex.getMessage());
            return "auth/activacion-error";
        }
    }
}