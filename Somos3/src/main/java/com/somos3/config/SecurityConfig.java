package com.somos3.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/index",
                    "/catalogo/**",
                    "/contacto",
                    "/contacto/**",
                    "/login",
                    "/registro",
                    "/activar",
                    "/acceso_denegado",
                    "/css/**",
                    "/img/**",
                    "/uploads/**",
                    "/js/**",
                    "/webjars/**",
                    "/error"
                ).permitAll()
                .requestMatchers("/categoria/**", "/producto/**", "/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .defaultSuccessUrl("/", false)
                .failureHandler((request, response, exception) -> {
                    String destino = exception instanceof DisabledException
                            ? "/login?pendiente" : "/login?error";
                    response.sendRedirect(request.getContextPath() + destino);
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso_denegado"));
        return http.build();
    }
}