package br.com.cardapio.adapters.in.web.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateProdutoDisponibilidadeRequest(
        @NotNull Boolean disponivel
) {
}
