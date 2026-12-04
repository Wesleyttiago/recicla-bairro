package com.reciclabairro.model.bonificacao;

import com.reciclabairro.model.base.EntidadeBase;
import com.reciclabairro.model.enums.TipoEstabelecimento;
import com.reciclabairro.model.usuario.Usuario;

import jakarta.persistence.*;

@Entity
public class Parceiro extends EntidadeBase {
    @OneToOne(optional = false)
    @JoinColumn(unique = true)
    private Usuario usuario;
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Usuario getUsuario() {
        return usuario;
    }

    private String nome;
    public String getNome() {
        return nome;
    }

    @Enumerated(EnumType.STRING)
    private TipoEstabelecimento tipo;
    public TipoEstabelecimento getTipo() {
        return tipo;
    }

    private String telefone;
    public String getTelefone() {
        return telefone;
    }

    private String email;
    public String getEmail() {
        return email;
    }

    private String endereco;
    public String getEndereco() {
        return endereco;
    }

    private boolean ativo;
    public boolean getAtivo() {
        return ativo;
    }

    protected Parceiro() {
    }

    public Parceiro(Usuario usuario, String nome, TipoEstabelecimento tipo, String telefone, String email, String endereco, boolean ativo) {
        this.usuario = usuario;
        this.nome = nome;
        this.tipo = tipo;
        this.telefone = telefone;
        this.email = email;
        this.endereco = endereco;
        this.ativo = ativo;
    }

    public void desativar() {
        ativo = false;
    }
}
