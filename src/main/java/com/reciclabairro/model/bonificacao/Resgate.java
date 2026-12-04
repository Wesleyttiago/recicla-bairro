package com.reciclabairro.model.bonificacao;

import com.reciclabairro.model.base.EntidadeBase;
import com.reciclabairro.model.enums.StatusResgate;
import com.reciclabairro.model.usuario.Usuario;

import jakarta.persistence.*;
import java.time.*;

@Entity
public class Resgate extends EntidadeBase {
    @ManyToOne(optional = false)
    private Usuario usuario;
    public Usuario getUsuario() {
        return usuario;
    }

    @ManyToOne(optional = false)
    private Recompensa recompensa;
    public Recompensa getRecompensa() {
        return recompensa;
    }

    @OneToOne(optional = false)
    private ExtratoPontos transacao;
    public ExtratoPontos getTransacao() {
        return transacao;
    }

    @Column(unique = true)
    private String codigoVoucher;
    public String getCodigoVoucher() {
        return codigoVoucher;
    }

    @Column(nullable = false, unique = true)
    private String chave;
    @com.fasterxml.jackson.annotation.JsonIgnore
    public String getChave() {
        return chave;
    }

    @Enumerated(EnumType.STRING)
    private StatusResgate status;
    public StatusResgate getStatus() {
        return status;
    }

    private LocalDateTime validade;
    public LocalDateTime getValidade() {
        return validade;
    }

    protected Resgate() {
    }

    public Resgate(Usuario usuario, Recompensa recompensa, ExtratoPontos transacao, String codigoVoucher, String chave, StatusResgate status, LocalDateTime validade) {
        this.usuario = usuario;
        this.recompensa = recompensa;
        this.transacao = transacao;
        this.codigoVoucher = codigoVoucher;
        this.chave = chave;
        this.status = status;
        this.validade = validade;
    }

    public void cancelar() {
        verificar();
        status = StatusResgate.CANCELADO;
    }

    public void utilizar() {
        verificar();
        status = StatusResgate.UTILIZADO;
    }

    public void expirar() {
        if (status == StatusResgate.EMITIDO && !validade.isAfter(LocalDateTime.now())) status = StatusResgate.EXPIRADO;
    }

    private void verificar() {
        if (status != StatusResgate.EMITIDO || !validade.isAfter(LocalDateTime.now())) throw new IllegalStateException("Voucher indisponível");
    }
}
