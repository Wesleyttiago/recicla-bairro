package com.reciclabairro.model.usuario;

import com.reciclabairro.model.base.EntidadeBase;
import com.reciclabairro.model.enums.Perfil;

import jakarta.persistence.*;

@Entity
public class Usuario extends EntidadeBase {
    @Column(nullable = false)
    private String nome;
    public String getNome() {
        return nome;
    }

    @Column(nullable = false, unique = true)
    private String email;
    public String getEmail() {
        return email;
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable = false)
    private String senha;
    public String getSenha() {
        return senha;
    }

    @Enumerated(EnumType.STRING)
    private Perfil perfil;
    public Perfil getPerfil() {
        return perfil;
    }

    private String telefone;
    public String getTelefone() {
        return telefone;
    }

    private String logradouro;
    public String getLogradouro() {
        return logradouro;
    }

    private String numero;
    public String getNumero() {
        return numero;
    }

    private String bairro;
    public String getBairro() {
        return bairro;
    }

    private String cep;
    public String getCep() {
        return cep;
    }

    protected Usuario() {
    }

    public Usuario(String nome, String email, String senha, Perfil perfil, String telefone, String logradouro, String numero, String bairro, String cep) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfil = perfil;
        this.telefone = telefone;
        this.logradouro = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.cep = cep;
    }

    public void atualizar(String nome, String telefone, String logradouro, String numero, String bairro, String cep) {
        this.nome = nome;
        this.telefone = telefone;
        this.logradouro = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.cep = cep;
    }

    public boolean podeSolicitar() {
        return perfil != Perfil.ADMIN && perfil != Perfil.PARCEIRO;
    }
}
