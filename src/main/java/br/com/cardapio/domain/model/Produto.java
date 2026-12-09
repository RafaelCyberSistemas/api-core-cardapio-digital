package br.com.cardapio.domain.model;

import java.util.Objects;
import java.util.UUID;

public record Produto(
        UUID id,
        UUID estabelecimentoId,
        String nome,
        double preco,
        CategoriaProduto categoria,
        String descricaoIngredientes,
        boolean disponivel,
        String imagem
) {
    public Produto {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(estabelecimentoId, "estabelecimentoId");
        nome = validarTexto(nome, "nome");
        Objects.requireNonNull(categoria, "categoria");
        descricaoIngredientes = validarTexto(descricaoIngredientes, "descricaoIngredientes");
        imagem = validarTexto(imagem, "imagem");
        if (preco <= 0) {
            throw new IllegalArgumentException("preco deve ser maior que zero");
        }
    }

    private static String validarTexto(String valor, String campo) {
        Objects.requireNonNull(valor, campo);
        if (valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return valor.trim();
    }
}
