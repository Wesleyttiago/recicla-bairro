package com.reciclabairro.service;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

public class Erros {
    public static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado");
    }

    public static void permitir(boolean ok) {
        if (!ok) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
    }
}
