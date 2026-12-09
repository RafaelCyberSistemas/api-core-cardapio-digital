package br.com.cardapio.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum CategoriaProduto {
    PETISCOS("petiscos"),
    SALGADOS("salgados"),
    DOCES("doces"),
    BEBIDAS_ALCOOLICAS("bebidas alcoolicas"),
    BEBIDAS_NAO_ALCOOLICAS("bebidas não alcoolicas"),
    SOBREMESAS("sobremesas"),
    LANCHES("lanches"),
    PRATOS_PRINCIPAIS("pratos principais"),
    CAFE_DA_MANHA("café da manha"),
    ALMOCO("almoço"),
    JANTAR("jantar"),
    SUCOS("sucos"),
    DESTILADOS("destilados"),
    CERVEJAS("cervejas"),
    CERVEJAS_ZERO("cervejas zero");

    private final String valor;

    CategoriaProduto(String valor) {
        this.valor = valor;
    }

    @JsonValue
    public String valor() {
        return valor;
    }

    @JsonCreator
    public static CategoriaProduto fromValor(String valor) {
        if (valor == null) {
            throw new IllegalArgumentException("categoria inválida");
        }
        return Arrays.stream(values())
                .filter(categoria -> categoria.valor.equalsIgnoreCase(valor.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("categoria inválida"));
    }
}
