package com.reciclabairro.model.enums;

public enum Volume {
    PEQUENO(15), MEDIO(40), GRANDE(100);
    public final int limite;
    Volume(int limite) {
        this.limite = limite;
    }
}
