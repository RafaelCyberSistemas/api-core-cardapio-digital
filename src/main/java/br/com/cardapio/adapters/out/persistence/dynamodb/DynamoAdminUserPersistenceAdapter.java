package br.com.cardapio.adapters.out.persistence.dynamodb;

import br.com.cardapio.adapters.out.persistence.dynamodb.item.AdminUserItem;
import br.com.cardapio.application.port.out.AdminUserRepositoryPort;
import br.com.cardapio.domain.model.AdminUser;
import br.com.cardapio.domain.model.UserRole;
import br.com.cardapio.infrastructure.config.DynamoDbProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@Primary
public class DynamoAdminUserPersistenceAdapter implements AdminUserRepositoryPort {

    private final DynamoDbTable<AdminUserItem> table;

    public DynamoAdminUserPersistenceAdapter(DynamoDbEnhancedClient enhancedClient, DynamoDbProperties properties) {
        this.table = enhancedClient.table(properties.tableName("usuarios"), TableSchema.fromBean(AdminUserItem.class));
    }

    @Override
    public AdminUser save(AdminUser user) {
        AdminUserItem item = toItem(user);
        table.putItem(item);
        return toDomain(item);
    }

    @Override
    public Optional<AdminUser> findByEmail(String email) {
        String normalized = email.toLowerCase();
        return table.scan().items().stream()
                .filter(item -> normalized.equals(item.getEmail()))
                .findFirst()
                .map(this::toDomain);
    }

    @Override
    public Optional<AdminUser> findById(UUID id) {
        AdminUserItem item = table.getItem(Key.builder().partitionValue(id.toString()).build());
        return Optional.ofNullable(item).map(this::toDomain);
    }

    @Override
    public List<AdminUser> findByRole(String role) {
        return table.scan().items().stream()
                .filter(item -> role.equals(item.getTipo()))
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<AdminUser> findByEstabelecimentoId(UUID estabelecimentoId) {
        String targetId = estabelecimentoId.toString();
        return table.scan().items().stream()
                .filter(item -> targetId.equals(item.getEstabelecimentoId()))
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public void deleteById(UUID id) {
        table.deleteItem(Key.builder().partitionValue(id.toString()).build());
    }

    private AdminUserItem toItem(AdminUser user) {
        AdminUserItem item = new AdminUserItem();
        item.setUsuarioId(user.getId().toString());
        item.setName(user.getName());
        item.setEmail(user.getEmail());
        item.setPasswordHash(user.getPasswordHash());
        item.setTipo(user.getRole().name());
        item.setEstabelecimentoId(user.getEstabelecimentoId() == null ? null : user.getEstabelecimentoId().toString());
        item.setActive(user.isActive());
        Set<String> permissions = user.getPermissions();
        item.setPermissoes(permissions.isEmpty() ? null : permissions);
        return item;
    }

    private AdminUser toDomain(AdminUserItem item) {
        return new AdminUser(
                UUID.fromString(item.getUsuarioId()),
                item.getName(),
                item.getEmail(),
                item.getPasswordHash(),
                UserRole.valueOf(item.getTipo()),
                item.getEstabelecimentoId() == null ? null : UUID.fromString(item.getEstabelecimentoId()),
                Boolean.TRUE.equals(item.getActive()),
                item.getPermissoes() == null ? Set.of() : item.getPermissoes()
        );
    }
}
