package com.reciclabairro.service;

import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.repository.*;
import com.reciclabairro.interfaces.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class UsuarioService implements Consulta<Usuario> {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public Usuario cadastrar(String nome, String email, String senha, Perfil perfil, String telefone, String logradouro, String numero, String bairro, String cep) {
        email = email.trim().toLowerCase(Locale.ROOT);
        if (repo.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já cadastrado");
        return repo.save(new Usuario(nome, email, encoder.encode(senha), perfil, telefone, logradouro, numero, bairro, cep));
    }

    public Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(Erros::naoEncontrado);
    }

    public List<Usuario> listar() {
        return repo.findAll();
    }

    public Usuario atual(String email) {
        return repo.findByEmail(email).orElseThrow(Erros::naoEncontrado);
    }

    public Usuario salvar(Usuario u) {
        return repo.save(u);
    }
}
