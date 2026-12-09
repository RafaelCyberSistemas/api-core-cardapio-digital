package br.com.cardapio.application.port.out;

import br.com.cardapio.domain.model.Produto;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepositoryPort {
    Produto save(Produto produto);

    List<Produto> findByEstabelecimentoId(UUID estabelecimentoId);

    Optional<Produto> findByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId);

    void deleteByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId);
}
