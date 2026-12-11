package com.somos3.controller;

import com.somos3.exception.NegocioException;
import com.somos3.service.RegistroService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final RegistroService registroService;
    private final MessageSource messageSource;

    public AuthController(RegistroService registroService, MessageSource messageSource) {
        this.registroService = registroService;
        this.messageSource = messageSource;
    }

    public static class RegistroForm {
        @NotBlank(message = "Ingrese su nombre")
        @Size(max = 100)
        private String nombre;
        @NotBlank(message = "Ingrese su correo")
        @Email(message = "Correo no válido")
        @Size(max = 150)
        private String correo;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
    }

    public static class ActivacionForm {
        @NotBlank(message = "Ingrese una contraseña")
        @Size(min = 8, max = 72, message = "Use entre 8 y 72 caracteres")
        private String contrasena;
        @NotBlank(message = "Confirme su contraseña")
        private String confirmarContrasena;

        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
        public String getConfirmarContrasena() { return confirmarContrasena; }
        public void setConfirmarContrasena(String confirmarContrasena) {
            this.confirmarContrasena = confirmarContrasena;
        }
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }

    @GetMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "auth/acceso_denegado";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("registroForm", new RegistroForm());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "auth/registro";
        }
        try {
            registroService.crearUsuario(form.getNombre(), form.getCorreo());
            redirect.addFlashAttribute("mensaje",
                    texto("registro.ok.correo", form.getCorreo().trim()));
            return "redirect:/login";
        } catch (NegocioException ex) {
            model.addAttribute("error", texto(ex.getClave(), ex.getArgs()));
            return "auth/registro";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", texto("registro.error.generico"));
            return "auth/registro";
        }
    }

    @GetMapping("/activar")
    public String mostrarActivacion(@RequestParam String correo, @RequestParam String clave, Model model) {
        try {
            registroService.activar(correo, clave);
            model.addAttribute("correo", correo);
            model.addAttribute("clave", clave);
            model.addAttribute("activacionForm", new ActivacionForm());
            return "auth/activar";
        } catch (NegocioException ex) {
            model.addAttribute("mensaje", texto(ex.getClave(), ex.getArgs()));
            return "auth/activacion-error";
        }
    }

    @PostMapping("/activar")
    public String activar(@RequestParam String correo, @RequestParam String clave,
                          @Valid @ModelAttribute("activacionForm") ActivacionForm form,
                          BindingResult result, Model model, RedirectAttributes redirect) {
        if (form.getContrasena() != null
                && !form.getContrasena().equals(form.getConfirmarContrasena())) {
            result.rejectValue("confirmarContrasena", "error.confirmacion",
                    texto("activar.error.noCoinciden"));
        }
        if (result.hasErrors()) {
            model.addAttribute("correo", correo);
            model.addAttribute("clave", clave);
            return "auth/activar";
        }
        try {
            registroService.activarCuenta(correo, clave, form.getContrasena());
            redirect.addFlashAttribute("mensaje", texto("activar.ok"));
            return "redirect:/login";
        } catch (NegocioException ex) {
            model.addAttribute("mensaje", texto(ex.getClave(), ex.getArgs()));
            return "auth/activacion-error";
        }
    }

    private String texto(String clave, Object... args) {
        return messageSource.getMessage(clave, args, clave, LocaleContextHolder.getLocale());
    }
}