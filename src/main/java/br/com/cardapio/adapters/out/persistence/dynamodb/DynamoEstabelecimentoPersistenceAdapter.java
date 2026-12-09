package br.com.cardapio.adapters.out.persistence.dynamodb;

import br.com.cardapio.adapters.out.persistence.dynamodb.item.EstabelecimentoItem;
import br.com.cardapio.application.port.out.EstabelecimentoRepositoryPort;
import br.com.cardapio.domain.model.Endereco;
import br.com.cardapio.domain.model.Estabelecimento;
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
public class DynamoEstabelecimentoPersistenceAdapter implements EstabelecimentoRepositoryPort {

    private final DynamoDbTable<EstabelecimentoItem> table;

    public DynamoEstabelecimentoPersistenceAdapter(DynamoDbEnhancedClient enhancedClient, DynamoDbProperties properties) {
        this.table = enhancedClient.table(properties.tableName("estabelecimentos"), TableSchema.fromBean(EstabelecimentoItem.class));
    }

    @Override
    public Estabelecimento save(Estabelecimento estabelecimento) {
        EstabelecimentoItem item = toItem(estabelecimento);
        table.putItem(item);
        return toDomain(item);
    }

    @Override
    public Optional<Estabelecimento> findById(UUID id) {
        EstabelecimentoItem item = table.getItem(Key.builder().partitionValue(id.toString()).build());
        return Optional.ofNullable(item).map(this::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }

    private EstabelecimentoItem toItem(Estabelecimento estabelecimento) {
        EstabelecimentoItem item = new EstabelecimentoItem();
        item.setEstabelecimentoId(estabelecimento.id().toString());
        item.setNomeRazaoSocial(estabelecimento.nomeRazaoSocial());
        item.setCpfCnpj(estabelecimento.cpfCnpj());
        item.setNomeResponsavel(estabelecimento.nomeResponsavel());
        item.setTelefone(estabelecimento.telefone());
        item.setWhatsapp(estabelecimento.whatsapp());
        item.setEnderecoLogradouro(estabelecimento.endereco().logradouro());
        item.setEnderecoBairro(estabelecimento.endereco().bairro());
        item.setEnderecoCidade(estabelecimento.endereco().cidade());
        item.setEnderecoCodigoPostal(estabelecimento.endereco().codigoPostal());
        item.setPublicSlug(estabelecimento.publicSlug());
        return item;
    }

    private Estabelecimento toDomain(EstabelecimentoItem item) {
        return new Estabelecimento(
                UUID.fromString(item.getEstabelecimentoId()),
                item.getNomeRazaoSocial(),
                item.getCpfCnpj(),
                item.getNomeResponsavel(),
                item.getTelefone(),
                item.getWhatsapp(),
                new Endereco(
                        item.getEnderecoLogradouro(),
                        item.getEnderecoBairro(),
                        item.getEnderecoCidade(),
                        item.getEnderecoCodigoPostal()
                ),
                item.getPublicSlug()
        );
    }
}
