package br.com.cardapio.adapters.out.persistence.dynamodb.item;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class MenuItem {
    private String estabelecimentoId;
    private String cardapioId;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("estabelecimento_id")
    public String getEstabelecimentoId() {
        return estabelecimentoId;
    }

    public void setEstabelecimentoId(String estabelecimentoId) {
        this.estabelecimentoId = estabelecimentoId;
    }

    @DynamoDbAttribute("cardapio_id")
    public String getCardapioId() {
        return cardapioId;
    }

    public void setCardapioId(String cardapioId) {
        this.cardapioId = cardapioId;
    }
}
