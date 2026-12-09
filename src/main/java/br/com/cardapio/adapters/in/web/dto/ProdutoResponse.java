package br.com.cardapio.adapters.in.web.dto;

import br.com.cardapio.domain.model.CategoriaProduto;
import br.com.cardapio.domain.model.Produto;

import java.util.UUID;

public record ProdutoResponse(
        UUID id,
        String nome,
        double preco,
        CategoriaProduto categoria,
        String descricaoIngredientes,
        boolean disponivel,
        String imagem
) {
    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(
                produto.id(),
                produto.nome(),
                produto.preco(),
                produto.categoria(),
                produto.descricaoIngredientes(),
                produto.disponivel(),
                produto.imagem()
        );
    }
}
