package com.reciclabairro.model.coleta;

import com.reciclabairro.model.base.EntidadeBase;

import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;

@Entity
public class HistoricoPesagem extends EntidadeBase {
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private Coleta coleta;
    public Coleta getColeta() {
        return coleta;
    }

    @Column(precision = 6, scale = 2)
    private BigDecimal peso;
    public BigDecimal getPeso() {
        return peso;
    }

    private LocalDateTime dataConclusao;
    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    private boolean confirmado;
    public boolean getConfirmado() {
        return confirmado;
    }

    private boolean contestado;
    public boolean getContestado() {
        return contestado;
    }

    protected HistoricoPesagem() {
    }

    public HistoricoPesagem(Coleta c, BigDecimal p) {
        coleta = c;
        peso = p;
        dataConclusao = LocalDateTime.now();
    }

    public void responder(boolean aceita) {
        if (confirmado || contestado) throw new IllegalStateException("Pesagem já respondida");
        confirmado = aceita;
        contestado = !aceita;
    }
}
