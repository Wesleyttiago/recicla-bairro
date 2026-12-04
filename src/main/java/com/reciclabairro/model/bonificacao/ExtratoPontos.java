package com.reciclabairro.model.bonificacao;

import com.reciclabairro.model.coleta.Coleta;
import com.reciclabairro.model.base.EntidadeBase;
import com.reciclabairro.model.enums.TipoTransacao;
import com.reciclabairro.model.usuario.Usuario;

import jakarta.persistence.*;
import java.time.*;

@Entity
public class ExtratoPontos extends EntidadeBase {
    @ManyToOne(optional = false)
    private Usuario usuario;
    public Usuario getUsuario() {
        return usuario;
    }

    @ManyToOne
    private Coleta coleta;
    public Coleta getColeta() {
        return coleta;
    }

    @Enumerated(EnumType.STRING)
    private TipoTransacao tipo;
    public TipoTransacao getTipo() {
        return tipo;
    }

    private int pontos;
    public int getPontos() {
        return pontos;
    }

    private LocalDateTime data;
    public LocalDateTime getData() {
        return data;
    }

    private LocalDate validade;
    public LocalDate getValidade() {
        return validade;
    }

    protected ExtratoPontos() {
    }

    public ExtratoPontos(Usuario usuario, Coleta coleta, TipoTransacao tipo, int pontos, LocalDateTime data, LocalDate validade) {
        this.usuario = usuario;
        this.coleta = coleta;
        this.tipo = tipo;
        this.pontos = pontos;
        this.data = data;
        this.validade = validade;
    }
}
