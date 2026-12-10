package com.somos3.config;

import com.somos3.service.UsuarioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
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
                    "/js/**",
                    "/webjars/**",
                    "/error"
                ).permitAll()

                .requestMatchers(
                    "/producto/**",
                    "/categoria/**",
                    "/usuario/**",
                    "/inventario/**",
                    "/admin/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/carrito/**",
                    "/facturar/carrito",
                    "/pedido/crear",
                    "/pedido/mis-pedidos/**"
                ).hasRole("CLIENTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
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
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso_denegado")
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
            );
        return http.build();
    }
    @Autowired
    public void configurerGlobal(
            AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService)
            throws Exception {

        build
            .userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder);
    }
}