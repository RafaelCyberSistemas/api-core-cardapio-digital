package br.com.cardapio.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "\"dev-produtos\"", indexes = {
        @Index(name = "idx_produto_estabelecimento_id", columnList = "estabelecimento_id")
})
public class ProdutoEntity {
    @Id
    @Column(name = "produto_id", nullable = false, updatable = false)
    private UUID produtoId;

    @Column(name = "estabelecimento_id", nullable = false)
    private UUID estabelecimentoId;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "preco", nullable = false)
    private double preco;

    @Column(name = "categoria", nullable = false)
    private String categoria;

    @Column(name = "descricao_ingredientes", nullable = false)
    private String descricaoIngredientes;

    @Column(name = "disponivel", nullable = false)
    private boolean disponivel;

    @Column(name = "imagem", nullable = false)
    private String imagem;

    public UUID getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(UUID produtoId) {
        this.produtoId = produtoId;
    }

    public UUID getEstabelecimentoId() {
        return estabelecimentoId;
    }

    public void setEstabelecimentoId(UUID estabelecimentoId) {
        this.estabelecimentoId = estabelecimentoId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescricaoIngredientes() {
        return descricaoIngredientes;
    }

    public void setDescricaoIngredientes(String descricaoIngredientes) {
        this.descricaoIngredientes = descricaoIngredientes;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }
}
