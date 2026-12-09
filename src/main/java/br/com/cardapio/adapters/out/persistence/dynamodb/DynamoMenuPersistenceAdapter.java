package br.com.cardapio.adapters.out.persistence.dynamodb;

import br.com.cardapio.adapters.out.persistence.dynamodb.item.MenuItem;
import br.com.cardapio.application.port.out.MenuRepositoryPort;
import br.com.cardapio.domain.model.Menu;
import br.com.cardapio.infrastructure.config.DynamoDbProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;
import java.util.UUID;

@Component
@Primary
public class DynamoMenuPersistenceAdapter implements MenuRepositoryPort {

    private final DynamoDbTable<MenuItem> table;

    public DynamoMenuPersistenceAdapter(DynamoDbEnhancedClient enhancedClient, DynamoDbProperties properties) {
        this.table = enhancedClient.table(properties.tableName("cardapios"), TableSchema.fromBean(MenuItem.class));
    }

    @Override
    public Menu save(Menu menu) {
        MenuItem item = new MenuItem();
        item.setEstabelecimentoId(menu.estabelecimentoId().toString());
        item.setCardapioId(menu.id().toString());
        table.putItem(item);
        return menu;
    }

    @Override
    public boolean existsByEstabelecimentoId(UUID estabelecimentoId) {
        MenuItem item = table.getItem(Key.builder().partitionValue(estabelecimentoId.toString()).build());
        return item != null;
    }

    @Override
    public Optional<Menu> findByEstabelecimentoId(UUID estabelecimentoId) {
        MenuItem item = table.getItem(Key.builder().partitionValue(estabelecimentoId.toString()).build());
        if (item == null) {
            return Optional.empty();
        }
        return Optional.of(new Menu(UUID.fromString(item.getCardapioId()), UUID.fromString(item.getEstabelecimentoId())));
    }
}
