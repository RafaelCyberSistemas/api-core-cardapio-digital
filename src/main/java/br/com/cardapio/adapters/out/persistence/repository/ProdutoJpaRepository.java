package br.com.cardapio.adapters.out.persistence.repository;

import br.com.cardapio.adapters.out.persistence.entity.ProdutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProdutoJpaRepository extends JpaRepository<ProdutoEntity, UUID> {
    List<ProdutoEntity> findByEstabelecimentoIdOrderByNomeAsc(UUID estabelecimentoId);

    Optional<ProdutoEntity> findByEstabelecimentoIdAndProdutoId(UUID estabelecimentoId, UUID produtoId);

    void deleteByEstabelecimentoIdAndProdutoId(UUID estabelecimentoId, UUID produtoId);
}
