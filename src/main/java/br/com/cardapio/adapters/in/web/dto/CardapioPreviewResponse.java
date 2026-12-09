package br.com.cardapio.adapters.in.web.dto;

import br.com.cardapio.application.service.ProdutoAdminService;

import java.util.List;
import java.util.UUID;

public record CardapioPreviewResponse(
        UUID cardapioId,
        UUID estabelecimentoId,
        List<ProdutoResponse> produtos
) {
    public static CardapioPreviewResponse from(ProdutoAdminService.CardapioPreview preview) {
        return new CardapioPreviewResponse(
                preview.cardapioId(),
                preview.estabelecimentoId(),
                preview.produtos().stream().map(ProdutoResponse::from).toList()
        );
    }
}
