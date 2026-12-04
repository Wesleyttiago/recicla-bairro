package com.reciclabairro.controller;

import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService s;
    public UsuarioController(UsuarioService s) {
        this.s = s;
    }

    public record Cadastro(@NotBlank String nome, @NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) @Pattern(regexp = ".*[0-9].*") String senha, @NotNull Perfil perfil, @NotBlank String telefone, @NotBlank String logradouro, @NotBlank String numero, @NotBlank String bairro, @Pattern(regexp = "[0-9]{8}") @NotNull String cep) {
    }

    public record Edicao(@NotBlank String nome, @NotBlank String telefone, @NotBlank String logradouro, @NotBlank String numero, @NotBlank String bairro, @NotNull @Pattern(regexp = "[0-9]{8}") String cep) {
    }

    @PostMapping
    public ResponseEntity<Usuario> cadastrar(@Valid @RequestBody Cadastro d) {
        Erros.permitir(d.perfil() != Perfil.ADMIN && d.perfil() != Perfil.PARCEIRO);
        return ResponseEntity.status(201).body(criar(d));
    }

    @PostMapping("/parceiros")
    public ResponseEntity<Usuario> parceiro(Principal p, @Valid @RequestBody Cadastro d) {
        Erros.permitir(s.atual(p.getName()).getPerfil() == Perfil.ADMIN && d.perfil() == Perfil.PARCEIRO);
        return ResponseEntity.status(201).body(criar(d));
    }

    private Usuario criar(Cadastro d) {
        return s.cadastrar(d.nome(), d.email(), d.senha(), d.perfil(), d.telefone(), d.logradouro(), d.numero(), d.bairro(), d.cep());
    }

    @GetMapping("/me")
    public Usuario me(Principal p) {
        return s.atual(p.getName());
    }

    @GetMapping
    public List<Usuario> listar(Principal p) {
        Erros.permitir(me(p).getPerfil() == Perfil.ADMIN);
        return s.listar();
    }

    @PutMapping("/me")
    public Usuario editar(Principal p, @Valid @RequestBody Edicao d) {
        Usuario u = me(p);
        u.atualizar(d.nome(), d.telefone(), d.logradouro(), d.numero(), d.bairro(), d.cep());
        return s.salvar(u);
    }

}
