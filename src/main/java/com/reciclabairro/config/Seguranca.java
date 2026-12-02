package com.reciclabairro.config;

import com.reciclabairro.repository.UsuarioRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;

@Configuration
public class Seguranca {
    @Bean PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean UserDetailsService usuarios(UsuarioRepository repo) {
        return email -> repo.findByEmail(email.toLowerCase(java.util.Locale.ROOT)).map(u -> User.withUsername(u.getEmail()).password(u.getSenha()).roles(u.getPerfil().name()).build()).orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Bean SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable()).sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a -> a.requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll().requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll().anyRequest().authenticated()).httpBasic(Customizer.withDefaults()).build();
    }
}
