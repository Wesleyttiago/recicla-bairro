package com.reciclabairro.model.bonificacao;

import com.reciclabairro.model.base.EntidadeBase;

import jakarta.persistence.*;

@Entity
public class Recompensa extends EntidadeBase {
    @ManyToOne(optional = false)
    private Parceiro parceiro;
    public Parceiro getParceiro() {
        return parceiro;
    }

    private String descricao;
    public String getDescricao() {
        return descricao;
    }

    private int custo;
    public int getCusto() {
        return custo;
    }

    private int estoque;
    public int getEstoque() {
        return estoque;
    }

    private boolean ativa;
    public boolean getAtiva() {
        return ativa;
    }

    protected Recompensa() {
    }

    public Recompensa(Parceiro parceiro, String descricao, int custo, int estoque, boolean ativa) {
        this.parceiro = parceiro;
        this.descricao = descricao;
        this.custo = custo;
        this.estoque = estoque;
        this.ativa = ativa;
    }

    public void editar(String descricao, int custo, int estoque) {
        if (custo <= 0 || estoque < 0) throw new IllegalArgumentException("Custo ou estoque inválido");
        this.descricao = descricao;
        this.custo = custo;
        this.estoque = estoque;
    }

    public void baixarEstoque() {
        if (!ativa || !parceiro.getAtivo() || estoque <= 0) throw new IllegalStateException("Recompensa indisponível");
        estoque--;
    }

    public void reporEstoque() {
        estoque++;
    }

    public void desativar() {
        ativa = false;
    }
}
