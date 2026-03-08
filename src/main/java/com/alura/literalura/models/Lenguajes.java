package com.alura.literalura.models;

public enum Lenguajes {

    ESPANOL("es"),
    INGLES("{en}"),
    FRANCES("fr"),
    PORTUGUES("pt");

    private String codigo;

    Lenguajes(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
