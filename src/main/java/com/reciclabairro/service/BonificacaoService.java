package com.reciclabairro.service;

import com.reciclabairro.model.bonificacao.ExtratoPontos;
import com.reciclabairro.model.bonificacao.Parceiro;
import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.bonificacao.Recompensa;
import com.reciclabairro.model.bonificacao.Resgate;
import com.reciclabairro.model.enums.StatusResgate;
import com.reciclabairro.model.enums.TipoEstabelecimento;
import com.reciclabairro.model.enums.TipoTransacao;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.repository.*;
import java.util.*;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

@Service
public class BonificacaoService {
    private final UsuarioRepository usuarios;
    private final ParceiroRepository parceiros;
    private final RecompensaRepository recompensas;
    private final ExtratoPontosRepository extrato;
    private final ResgateRepository resgates;
    public BonificacaoService(UsuarioRepository u, ParceiroRepository p, RecompensaRepository r, ExtratoPontosRepository e, ResgateRepository g) {
        usuarios = u;
        parceiros = p;
        recompensas = r;
        extrato = e;
        resgates = g;
    }

    public void admin(Usuario u) {
        Erros.permitir(u.getPerfil() == Perfil.ADMIN);
    }

    public Parceiro parceiro(Usuario admin, Long id, String nome, TipoEstabelecimento tipo, String tel, String email, String endereco) {
        admin(admin);
        Usuario u = usuarios.findById(id).orElseThrow(Erros::naoEncontrado);
        if (u.getPerfil() != Perfil.PARCEIRO) throw new IllegalArgumentException("Login deve ser PARCEIRO");
        return parceiros.save(new Parceiro(u, nome, tipo, tel, email, endereco, true));
    }

    public List<Parceiro> parceiros(Usuario u) {
        return parceiros.findAll().stream().filter(p -> p.getAtivo() || u.getPerfil() == Perfil.ADMIN).toList();
    }

    @Transactional
    public void desativarParceiro(Usuario u, Long id) {
        admin(u);
        parceiros.bloquear(id).orElseThrow(Erros::naoEncontrado).desativar();
    }

    public Recompensa criar(Usuario u, Long id, String desc, int custo, int estoque) {
        admin(u);
        Parceiro p = parceiros.findById(id).orElseThrow(Erros::naoEncontrado);
        return recompensas.save(new Recompensa(p, desc, custo, estoque, true));
    }

    public List<Recompensa> recompensas(Usuario u) {
        return recompensas.findAll().stream().filter(r -> u.getPerfil() == Perfil.ADMIN || (r.getAtiva() && r.getParceiro().getAtivo())).toList();
    }

    @Transactional
    public Recompensa editar(Usuario u, Long id, String desc, int custo, int estoque) {
        admin(u);
        Recompensa r = recompensas.bloquear(id).orElseThrow(Erros::naoEncontrado);
        r.editar(desc, custo, estoque);
        return r;
    }

    @Transactional
    public void desativar(Usuario u, Long id) {
        admin(u);
        recompensas.bloquear(id).orElseThrow(Erros::naoEncontrado).desativar();
    }

    public long saldo(Usuario u) {
        return extrato.saldo(u.getId());
    }

    public List<ExtratoPontos> extrato(Usuario u) {
        return extrato.findByUsuarioIdOrderByIdAsc(u.getId());
    }

    @Transactional
    public Resgate resgatar(Usuario u, Long id, String chave) {
        Erros.permitir(u.podeSolicitar());
        usuarios.bloquear(u.getId()).orElseThrow(Erros::naoEncontrado);
        String chaveUsuario = u.getId() + ":" + chave;
        Optional<Resgate> anterior = resgates.findByChave(chaveUsuario);
        if (anterior.isPresent()) {
            if (!anterior.get().getRecompensa().getId().equals(id)) throw new IllegalStateException("Chave já usada para outra recompensa");
            return anterior.get();
        }
        Recompensa r = recompensas.bloquear(id).orElseThrow(Erros::naoEncontrado);
        if (saldo(u) < r.getCusto()) throw new IllegalStateException("Saldo insuficiente");
        r.baixarEstoque();
        ExtratoPontos e = extrato.save(new ExtratoPontos(u, null, TipoTransacao.RESGATE, - r.getCusto(), LocalDateTime.now(), null));
        return resgates.save(new Resgate(u, r, e, UUID.randomUUID().toString(), chaveUsuario, StatusResgate.EMITIDO, LocalDateTime.now().plusDays(30)));
    }

    @Transactional
    public void cancelar(Usuario u, Long id) {
        usuarios.bloquear(u.getId()).orElseThrow(Erros::naoEncontrado);
        Resgate g = resgates.bloquear(id).orElseThrow(Erros::naoEncontrado);
        Erros.permitir(g.getUsuario().getId().equals(u.getId()));
        g.cancelar();
        Recompensa r = recompensas.bloquear(g.getRecompensa().getId()).orElseThrow(Erros::naoEncontrado);
        r.reporEstoque();
        extrato.save(new ExtratoPontos(u, null, TipoTransacao.ESTORNO, - g.getTransacao().getPontos(), LocalDateTime.now(), null));
    }

    @Transactional
    public void validar(Usuario u, String codigo) {
        Erros.permitir(u.getPerfil() == Perfil.PARCEIRO);
        Resgate g = resgates.findByCodigoVoucher(codigo).orElseThrow(Erros::naoEncontrado);
        Erros.permitir(g.getRecompensa().getParceiro().getUsuario().getId().equals(u.getId()));
        g.utilizar();
    }

    public List<Resgate> resgates(Usuario u) {
        return resgates.findAll().stream().filter(g -> g.getUsuario().getId().equals(u.getId())).toList();
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void expirarVouchers() {
        for (Resgate g : resgates.findAll()) if (g.getStatus() == StatusResgate.EMITIDO && !g.getValidade().isAfter(LocalDateTime.now())) resgates.bloquear(g.getId()).orElseThrow().expirar();
    }

    @Scheduled(fixedDelay = 3600000)
    @Transactional
    public void expirarPontos() {
        for (Usuario u : usuarios.findAll()) {
            usuarios.bloquear(u.getId()).orElseThrow();
            long vencidos = 0, movimentos = 0;
            for (ExtratoPontos e : extrato(u)) {
                if (e.getTipo() == TipoTransacao.GANHO) {
                    if (!e.getValidade().isAfter(LocalDate.now())) vencidos += e.getPontos();
                } else movimentos += e.getPontos();
            }
            long valor = Math.min(saldo(u), Math.max(0, vencidos + movimentos));
            if (valor > 0) extrato.save(new ExtratoPontos(u, null, TipoTransacao.EXPIRACAO, - Math.toIntExact(valor), LocalDateTime.now(), null));
        }
    }
}
