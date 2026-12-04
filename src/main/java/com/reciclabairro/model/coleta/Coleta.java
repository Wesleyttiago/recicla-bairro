package com.reciclabairro.model.coleta;

import com.reciclabairro.model.base.EntidadeBase;
import com.reciclabairro.model.enums.Material;
import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.enums.Periodo;
import com.reciclabairro.model.enums.StatusColeta;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.model.enums.Volume;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;

@Entity
public class Coleta extends EntidadeBase {
    @ManyToOne(optional = false)
    private Usuario solicitante;
    public Usuario getSolicitante() {
        return solicitante;
    }

    @ManyToOne
    private Usuario catador;
    public Usuario getCatador() {
        return catador;
    }

    @ManyToOne
    private Usuario agendador;
    public Usuario getAgendador() {
        return agendador;
    }

    @Enumerated(EnumType.STRING)
    private Material material;
    public Material getMaterial() {
        return material;
    }

    @Enumerated(EnumType.STRING)
    private Volume volume;
    public Volume getVolume() {
        return volume;
    }

    @Column(length = 1000)
    private String observacoes;
    public String getObservacoes() {
        return observacoes;
    }

    private LocalDateTime dataSolicitacao;
    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    private LocalDate dataAgendada;
    public LocalDate getDataAgendada() {
        return dataAgendada;
    }

    @Enumerated(EnumType.STRING)
    private Periodo periodo;
    public Periodo getPeriodo() {
        return periodo;
    }

    @Enumerated(EnumType.STRING)
    private StatusColeta status;
    public StatusColeta getStatus() {
        return status;
    }

    protected Coleta() {
    }

    public Coleta(Usuario u, Material m, Volume v, String obs) {
        solicitante = u;
        material = m;
        volume = v;
        observacoes = obs;
        dataSolicitacao = LocalDateTime.now();
        status = StatusColeta.SOLICITADA;
    }

    public void agendar(Usuario admin, LocalDate data, Periodo p) {
        exigir(admin.getPerfil() == Perfil.ADMIN, "Somente ADMIN");
        exigir(status == StatusColeta.SOLICITADA, "Coleta não solicitada");
        exigir(!data.isBefore(LocalDate.now()), "Data passada");
        agendador = admin;
        dataAgendada = data;
        periodo = p;
        status = StatusColeta.AGENDADA;
    }

    public void aceitar(Usuario u) {
        exigir(u.getPerfil() == Perfil.CATADOR || u.getPerfil() == Perfil.COOPERATIVA, "Perfil inválido");
        exigir(status == StatusColeta.AGENDADA, "Coleta não agendada");
        exigir(!u.getId().equals(solicitante.getId()), "Não aceite sua coleta");
        catador = u;
        status = StatusColeta.EM_ANDAMENTO;
    }

    public void concluir(Usuario u, BigDecimal peso) {
        exigir(status == StatusColeta.EM_ANDAMENTO && catador.getId().equals(u.getId()), "Somente catador titular");
        exigir(peso.signum() > 0 && peso.compareTo(BigDecimal.valueOf(volume.limite)) <= 0, "Peso fora do limite");
        status = StatusColeta.CONCLUIDA;
    }

    public void cancelar() {
        exigir(status == StatusColeta.SOLICITADA || status == StatusColeta.AGENDADA, "Coleta não pode ser cancelada");
        status = StatusColeta.CANCELADA;
    }

    private void exigir(boolean ok, String msg) {
        if (!ok) throw new IllegalStateException(msg);
    }
}
