package br.com.cardapio.adapters.out.persistence;

import br.com.cardapio.adapters.out.persistence.entity.ProdutoEntity;
import br.com.cardapio.adapters.out.persistence.repository.ProdutoJpaRepository;
import br.com.cardapio.application.port.out.ProdutoRepositoryPort;
import br.com.cardapio.domain.model.CategoriaProduto;
import br.com.cardapio.domain.model.Produto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProdutoPersistenceAdapter implements ProdutoRepositoryPort {
    private final ProdutoJpaRepository repository;

    public ProdutoPersistenceAdapter(ProdutoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Produto save(Produto produto) {
        ProdutoEntity entity = toEntity(produto);
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Produto> findByEstabelecimentoId(UUID estabelecimentoId) {
        return repository.findByEstabelecimentoIdOrderByNomeAsc(estabelecimentoId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Produto> findByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId) {
        return repository.findByEstabelecimentoIdAndProdutoId(estabelecimentoId, produtoId).map(this::toDomain);
    }

    @Override
    public void deleteByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId) {
        repository.deleteByEstabelecimentoIdAndProdutoId(estabelecimentoId, produtoId);
    }

    private ProdutoEntity toEntity(Produto produto) {
        ProdutoEntity entity = new ProdutoEntity();
        entity.setProdutoId(produto.id());
        entity.setEstabelecimentoId(produto.estabelecimentoId());
        entity.setNome(produto.nome());
        entity.setPreco(produto.preco());
        entity.setCategoria(produto.categoria().valor());
        entity.setDescricaoIngredientes(produto.descricaoIngredientes());
        entity.setDisponivel(produto.disponivel());
        entity.setImagem(produto.imagem());
        return entity;
    }

    private Produto toDomain(ProdutoEntity entity) {
        return new Produto(
                entity.getProdutoId(),
                entity.getEstabelecimentoId(),
                entity.getNome(),
                entity.getPreco(),
                CategoriaProduto.fromValor(entity.getCategoria()),
                entity.getDescricaoIngredientes(),
                entity.isDisponivel(),
                entity.getImagem()
        );
    }
}
