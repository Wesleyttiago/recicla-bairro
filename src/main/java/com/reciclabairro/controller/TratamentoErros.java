package com.reciclabairro.controller;

import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;

@RestControllerAdvice
public class TratamentoErros {
    private ResponseEntity<Map<String, String>> erro(int status, String msg) {
        return ResponseEntity.status(status).body(Map.of("erro", msg));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> status(ResponseStatusException e) {
        return erro(e.getStatusCode().value(), e.getReason() == null ? "Erro":e.getReason());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, String>> invalido(Exception e) {
        return erro(400, e instanceof IllegalArgumentException ? e.getMessage():"Dados inválidos");
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflito(IllegalStateException e) {
        return erro(409, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridade() {
        return erro(409, "Conflito de integridade dos dados");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> interno(Exception e) {
        return erro(500, "Erro interno do servidor");
    }

}
