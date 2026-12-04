package com.reciclabairro.config;

import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.service.UsuarioService;
import com.reciclabairro.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class Inicializacao {
    @Bean CommandLineRunner admin(UsuarioService s, UsuarioRepository r, @Value("${app.admin.password:}") String senha) {
        return args -> {
            if (!senha.isBlank() && !r.existsByEmail("admin@reciclabairro.local")) s.cadastrar("Administrador", "admin@reciclabairro.local", senha, Perfil.ADMIN, "00000000000", "Sede", "1", "Centro", "00000000");
        };
    }
}
