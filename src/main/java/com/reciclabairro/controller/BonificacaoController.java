package com.reciclabairro.controller;

import com.reciclabairro.model.bonificacao.ExtratoPontos;
import com.reciclabairro.model.bonificacao.Parceiro;
import com.reciclabairro.model.bonificacao.Recompensa;
import com.reciclabairro.model.bonificacao.Resgate;
import com.reciclabairro.model.enums.TipoEstabelecimento;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BonificacaoController {
    private final BonificacaoService s;
    private final UsuarioService usuarios;
    public BonificacaoController(BonificacaoService s, UsuarioService u) {
        this.s = s;
        usuarios = u;
    }

    private Usuario u(Principal p) {
        return usuarios.atual(p.getName());
    }

    public record CadastroParceiro(@NotNull Long usuarioId, @NotBlank String nome, @NotNull TipoEstabelecimento tipo, @NotBlank String telefone, @Email @NotBlank String email, @NotBlank String endereco) {
    }

    public record CadastroRecompensa(@NotNull Long parceiroId, @NotBlank String descricao, @Positive int custo, @PositiveOrZero int estoque) {
    }

    public record Edicao(@NotBlank String descricao, @Positive int custo, @PositiveOrZero int estoque) {
    }

    public record Pedido(@NotNull Long recompensaId, @NotBlank @Size(max = 100) String chave) {
    }

    public record Voucher(@NotBlank String codigo) {
    }

    @PostMapping("/parceiros")
    public ResponseEntity<Parceiro> parceiro(Principal p, @Valid @RequestBody CadastroParceiro d) {
        return ResponseEntity.status(201).body(s.parceiro(u(p), d.usuarioId(), d.nome(), d.tipo(), d.telefone(), d.email(), d.endereco()));
    }

    @GetMapping("/parceiros")
    public List<Parceiro> parceiros(Principal p) {
        return s.parceiros(u(p));
    }

    @DeleteMapping("/parceiros/{id}")
    public ResponseEntity<Void> desativarParceiro(Principal p, @PathVariable Long id) {
        s.desativarParceiro(u(p), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recompensas")
    public ResponseEntity<Recompensa> recompensa(Principal p, @Valid @RequestBody CadastroRecompensa d) {
        return ResponseEntity.status(201).body(s.criar(u(p), d.parceiroId(), d.descricao(), d.custo(), d.estoque()));
    }

    @GetMapping("/recompensas")
    public List<Recompensa> recompensas(Principal p) {
        return s.recompensas(u(p));
    }

    @PutMapping("/recompensas/{id}")
    public Recompensa editar(Principal p, @PathVariable Long id, @Valid @RequestBody Edicao d) {
        return s.editar(u(p), id, d.descricao(), d.custo(), d.estoque());
    }

    @DeleteMapping("/recompensas/{id}")
    public ResponseEntity<Void> excluir(Principal p, @PathVariable Long id) {
        s.desativar(u(p), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pontos/saldo")
    public Map<String, Long> saldo(Principal p) {
        return Map.of("saldo", s.saldo(u(p)));
    }

    @GetMapping("/pontos/extrato")
    public List<ExtratoPontos> extrato(Principal p) {
        return s.extrato(u(p));
    }

    @PostMapping("/resgates")
    public ResponseEntity<Resgate> resgatar(Principal p, @Valid @RequestBody Pedido d) {
        return ResponseEntity.status(201).body(s.resgatar(u(p), d.recompensaId(), d.chave()));
    }

    @GetMapping("/resgates")
    public List<Resgate> listar(Principal p) {
        return s.resgates(u(p));
    }

    @DeleteMapping("/resgates/{id}")
    public ResponseEntity<Void> cancelar(Principal p, @PathVariable Long id) {
        s.cancelar(u(p), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/resgates/validar")
    public ResponseEntity<Void> validar(Principal p, @Valid @RequestBody Voucher d) {
        s.validar(u(p), d.codigo());
        return ResponseEntity.noContent().build();
    }

}
