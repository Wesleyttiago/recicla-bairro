package com.reciclabairro.interfaces;

import java.util.List;

public interface Consulta<T> {
    List<T> listar();
    T buscar(Long id);
}
