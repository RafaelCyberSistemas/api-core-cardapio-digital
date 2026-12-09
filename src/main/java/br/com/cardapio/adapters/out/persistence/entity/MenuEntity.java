package br.com.cardapio.adapters.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "\"dev-cardapios\"", indexes = {
        @Index(name = "idx_menus_estabelecimento_id", columnList = "estabelecimento_id", unique = true)
})
public class MenuEntity {
    @Id
    @Column(name = "estabelecimento_id", nullable = false, updatable = false)
    private UUID estabelecimentoId;

    @Column(name = "cardapio_id", nullable = false)
    private UUID id;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getEstabelecimentoId() {
        return estabelecimentoId;
    }

    public void setEstabelecimentoId(UUID estabelecimentoId) {
        this.estabelecimentoId = estabelecimentoId;
    }
}
