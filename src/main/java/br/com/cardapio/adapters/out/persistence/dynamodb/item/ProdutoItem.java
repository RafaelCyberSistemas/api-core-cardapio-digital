package br.com.cardapio.adapters.out.persistence.dynamodb.item;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
public class ProdutoItem {
    private String estabelecimentoId;
    private String produtoId;
    private String nome;
    private Double preco;
    private String categoria;
    private String descricaoIngredientes;
    private Boolean disponivel;
    private String imagem;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("estabelecimento_id")
    public String getEstabelecimentoId() {
        return estabelecimentoId;
    }

    public void setEstabelecimentoId(String estabelecimentoId) {
        this.estabelecimentoId = estabelecimentoId;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("produto_id")
    public String getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(String produtoId) {
        this.produtoId = produtoId;
    }

    @DynamoDbAttribute("nome")
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @DynamoDbAttribute("preco")
    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    @DynamoDbAttribute("categoria")
    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    @DynamoDbAttribute("descricao_ingredientes")
    public String getDescricaoIngredientes() {
        return descricaoIngredientes;
    }

    public void setDescricaoIngredientes(String descricaoIngredientes) {
        this.descricaoIngredientes = descricaoIngredientes;
    }

    @DynamoDbAttribute("disponivel")
    public Boolean getDisponivel() {
        return disponivel;
    }

    public void setDisponivel(Boolean disponivel) {
        this.disponivel = disponivel;
    }

    @DynamoDbAttribute("imagem")
    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }
}
