package com.reciclabairro.service;

import com.reciclabairro.model.coleta.Coleta;
import com.reciclabairro.model.bonificacao.ExtratoPontos;
import com.reciclabairro.model.coleta.HistoricoPesagem;
import com.reciclabairro.model.enums.Material;
import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.enums.Periodo;
import com.reciclabairro.model.enums.StatusColeta;
import com.reciclabairro.model.enums.TipoTransacao;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.model.enums.Volume;
import com.reciclabairro.repository.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;

@Service
public class ColetaService {
    private final ColetaRepository coletas;
    private final UsuarioRepository usuarios;
    private final HistoricoPesagemRepository historicos;
    private final ExtratoPontosRepository extrato;
    public ColetaService(ColetaRepository c, UsuarioRepository u, HistoricoPesagemRepository h, ExtratoPontosRepository e) {
        coletas = c;
        usuarios = u;
        historicos = h;
        extrato = e;
    }

    @Transactional
    public Coleta solicitar(Usuario u, Material m, Volume v, String obs) {
        Erros.permitir(u.podeSolicitar());
        usuarios.bloquear(u.getId()).orElseThrow(Erros::naoEncontrado);
        if (coletas.countBySolicitanteIdAndStatusIn(u.getId(), List.of(StatusColeta.SOLICITADA, StatusColeta.AGENDADA, StatusColeta.EM_ANDAMENTO)) >= 3) throw new IllegalStateException("Limite de três coletas abertas");
        return coletas.save(new Coleta(u, m, v, obs));
    }

    public boolean visivel(Coleta c, Usuario u) {
        return u.getPerfil() == Perfil.ADMIN || c.getSolicitante().getId().equals(u.getId()) || (c.getCatador() != null && c.getCatador().getId().equals(u.getId())) || ((u.getPerfil() == Perfil.CATADOR || u.getPerfil() == Perfil.COOPERATIVA) && c.getStatus() == StatusColeta.AGENDADA);
    }

    public List<Coleta> listar(Usuario u) {
        return coletas.findAll().stream().filter(c -> visivel(c, u)).toList();
    }

    public Coleta buscar(Long id, Usuario u) {
        Coleta c = coletas.findById(id).orElseThrow(Erros::naoEncontrado);
        Erros.permitir(visivel(c, u));
        return c;
    }

    private Coleta bloquear(Long id) {
        return coletas.bloquear(id).orElseThrow(Erros::naoEncontrado);
    }

    @Transactional
    public Coleta agendar(Long id, Usuario u, LocalDate data, Periodo p) {
        Erros.permitir(u.getPerfil() == Perfil.ADMIN);
        Coleta c = bloquear(id);
        c.agendar(u, data, p);
        return c;
    }

    @Transactional
    public Coleta aceitar(Long id, Usuario u) {
        Erros.permitir(u.getPerfil() == Perfil.CATADOR || u.getPerfil() == Perfil.COOPERATIVA);
        Coleta c = bloquear(id);
        c.aceitar(u);
        return c;
    }

    @Transactional
    public HistoricoPesagem pesar(Long id, Usuario u, BigDecimal peso) {
        Coleta c = bloquear(id);
        Erros.permitir(c.getCatador() != null && c.getCatador().getId().equals(u.getId()));
        c.concluir(u, peso);
        return historicos.save(new HistoricoPesagem(c, peso));
    }

    @Transactional
    public void cancelar(Long id, Usuario u) {
        Coleta c = bloquear(id);
        Erros.permitir(u.getPerfil() == Perfil.ADMIN || c.getSolicitante().getId().equals(u.getId()));
        c.cancelar();
    }

    @Transactional
    public HistoricoPesagem responder(Long id, Usuario u, boolean aceita) {
        Coleta c = bloquear(id);
        Erros.permitir(c.getSolicitante().getId().equals(u.getId()));
        HistoricoPesagem h = historicos.findByColetaId(id).orElseThrow(Erros::naoEncontrado);
        if (h.getDataConclusao().plusHours(48).isBefore(LocalDateTime.now())) throw new IllegalStateException("Prazo encerrado");
        responderInterno(h, aceita);
        return h;
    }

    private void responderInterno(HistoricoPesagem h, boolean aceita) {
        h.responder(aceita);
        if (!aceita) return;
        Coleta c = h.getColeta();
        int pontos = h.getPeso().multiply(BigDecimal.TEN).intValue();
        if (pontos == 0) return;
        List<Usuario> pessoas = new ArrayList<>(List.of(c.getSolicitante(), c.getCatador()));
        pessoas.sort(Comparator.comparing(Usuario::getId));
        for (Usuario u : pessoas) {
            usuarios.bloquear(u.getId()).orElseThrow(Erros::naoEncontrado);
            extrato.save(new ExtratoPontos(u, c, TipoTransacao.GANHO, pontos, LocalDateTime.now(), LocalDate.now().plusMonths(12)));
        }
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void confirmarPendentes() {
        for (Long id : historicos.pendentes(LocalDateTime.now().minusHours(48))) {
            bloquear(id);
            HistoricoPesagem atual = historicos.findByColetaId(id).orElseThrow();
            if (!atual.getConfirmado() && !atual.getContestado()) responderInterno(atual, true);
        }
    }
}
