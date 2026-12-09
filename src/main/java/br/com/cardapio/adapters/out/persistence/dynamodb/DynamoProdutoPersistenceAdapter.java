package br.com.cardapio.adapters.out.persistence.dynamodb;

import br.com.cardapio.adapters.out.persistence.dynamodb.item.ProdutoItem;
import br.com.cardapio.application.port.out.ProdutoRepositoryPort;
import br.com.cardapio.domain.model.CategoriaProduto;
import br.com.cardapio.domain.model.Produto;
import br.com.cardapio.infrastructure.config.DynamoDbProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Primary
public class DynamoProdutoPersistenceAdapter implements ProdutoRepositoryPort {
    private final DynamoDbTable<ProdutoItem> table;

    public DynamoProdutoPersistenceAdapter(DynamoDbEnhancedClient enhancedClient, DynamoDbProperties properties) {
        this.table = enhancedClient.table(properties.tableName("produtos"), TableSchema.fromBean(ProdutoItem.class));
    }

    @Override
    public Produto save(Produto produto) {
        ProdutoItem item = toItem(produto);
        table.putItem(item);
        return toDomain(item);
    }

    @Override
    public List<Produto> findByEstabelecimentoId(UUID estabelecimentoId) {
        return table.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(estabelecimentoId.toString()).build()))
                .items()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Produto> findByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId) {
        ProdutoItem item = table.getItem(Key.builder()
                .partitionValue(estabelecimentoId.toString())
                .sortValue(produtoId.toString())
                .build());
        return Optional.ofNullable(item).map(this::toDomain);
    }

    @Override
    public void deleteByEstabelecimentoIdAndId(UUID estabelecimentoId, UUID produtoId) {
        table.deleteItem(Key.builder()
                .partitionValue(estabelecimentoId.toString())
                .sortValue(produtoId.toString())
                .build());
    }

    private ProdutoItem toItem(Produto produto) {
        ProdutoItem item = new ProdutoItem();
        item.setProdutoId(produto.id().toString());
        item.setEstabelecimentoId(produto.estabelecimentoId().toString());
        item.setNome(produto.nome());
        item.setPreco(produto.preco());
        item.setCategoria(produto.categoria().valor());
        item.setDescricaoIngredientes(produto.descricaoIngredientes());
        item.setDisponivel(produto.disponivel());
        item.setImagem(produto.imagem());
        return item;
    }

    private Produto toDomain(ProdutoItem item) {
        return new Produto(
                UUID.fromString(item.getProdutoId()),
                UUID.fromString(item.getEstabelecimentoId()),
                item.getNome(),
                item.getPreco(),
                CategoriaProduto.fromValor(item.getCategoria()),
                item.getDescricaoIngredientes(),
                Boolean.TRUE.equals(item.getDisponivel()),
                item.getImagem()
        );
    }
}
