package br.com.cardapio.adapters.in.web.dto;

import br.com.cardapio.domain.model.CategoriaProduto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateProdutoRequest(
        @NotBlank String nome,
        @NotNull @Positive Double preco,
        @NotNull CategoriaProduto categoria,
        @NotBlank String descricaoIngredientes,
        @NotNull Boolean disponivel,
        @NotBlank String imagem
) {
}
