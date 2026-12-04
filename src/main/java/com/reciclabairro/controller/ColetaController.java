package com.reciclabairro.controller;

import com.reciclabairro.model.coleta.Coleta;
import com.reciclabairro.model.coleta.HistoricoPesagem;
import com.reciclabairro.model.enums.Material;
import com.reciclabairro.model.enums.Periodo;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.model.enums.Volume;
import com.reciclabairro.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coletas")
public class ColetaController {
    private final ColetaService s;
    private final UsuarioService usuarios;
    public ColetaController(ColetaService s, UsuarioService u) {
        this.s = s;
        usuarios = u;
    }

    private Usuario u(Principal p) {
        return usuarios.atual(p.getName());
    }

    public record Solicitacao(@NotNull Material material, @NotNull Volume volume, @Size(max = 1000) String observacoes) {
    }

    public record Agenda(@NotNull LocalDate data, @NotNull Periodo periodo) {
    }

    public record Peso(@NotNull @DecimalMin(value = "0.01") @Digits(integer = 3, fraction = 2) BigDecimal peso) {
    }

    public record Confirmacao(@NotNull Boolean aceita) {
    }

    @PostMapping
    public ResponseEntity<Coleta> solicitar(Principal p, @Valid @RequestBody Solicitacao d) {
        return ResponseEntity.status(201).body(s.solicitar(u(p), d.material(), d.volume(), d.observacoes()));
    }

    @GetMapping
    public List<Coleta> listar(Principal p) {
        return s.listar(u(p));
    }

    @GetMapping("/{id}")
    public Coleta buscar(Principal p, @PathVariable Long id) {
        return s.buscar(id, u(p));
    }

    @PatchMapping("/{id}/agendar")
    public Coleta agendar(Principal p, @PathVariable Long id, @Valid @RequestBody Agenda d) {
        return s.agendar(id, u(p), d.data(), d.periodo());
    }

    @PatchMapping("/{id}/aceitar")
    public Coleta aceitar(Principal p, @PathVariable Long id) {
        return s.aceitar(id, u(p));
    }

    @PostMapping("/{id}/pesagem")
    public ResponseEntity<HistoricoPesagem> pesar(Principal p, @PathVariable Long id, @Valid @RequestBody Peso d) {
        return ResponseEntity.status(201).body(s.pesar(id, u(p), d.peso()));
    }

    @PatchMapping("/{id}/confirmacao")
    public HistoricoPesagem confirmar(Principal p, @PathVariable Long id, @Valid @RequestBody Confirmacao d) {
        return s.responder(id, u(p), d.aceita());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(Principal p, @PathVariable Long id) {
        s.cancelar(id, u(p));
        return ResponseEntity.noContent().build();
    }

}
