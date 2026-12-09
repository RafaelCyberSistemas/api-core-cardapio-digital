package br.com.cardapio.application.service;

import br.com.cardapio.application.port.out.MenuRepositoryPort;
import br.com.cardapio.application.port.out.ProdutoRepositoryPort;
import br.com.cardapio.domain.model.CategoriaProduto;
import br.com.cardapio.domain.exception.NotFoundException;
import br.com.cardapio.domain.model.Menu;
import br.com.cardapio.domain.model.Produto;
import br.com.cardapio.infrastructure.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ProdutoAdminService {
    private final ProdutoRepositoryPort produtoRepository;
    private final MenuRepositoryPort menuRepository;

    public ProdutoAdminService(ProdutoRepositoryPort produtoRepository, MenuRepositoryPort menuRepository) {
        this.produtoRepository = produtoRepository;
        this.menuRepository = menuRepository;
    }

    public Produto cadastrar(UsuarioAutenticado usuario, String nome, double preco, CategoriaProduto categoria, String descricaoIngredientes, boolean disponivel, String imagem) {
        UUID estabelecimentoId = obterEstabelecimentoId(usuario);
        validarMenuExistente(estabelecimentoId);
        Produto produto = new Produto(
                UUID.randomUUID(),
                estabelecimentoId,
                nome,
                preco,
                categoria,
                descricaoIngredientes,
                disponivel,
                imagem
        );
        return produtoRepository.save(produto);
    }

    public List<Produto> listar(UsuarioAutenticado usuario) {
        return produtoRepository.findByEstabelecimentoId(obterEstabelecimentoId(usuario)).stream()
                .sorted(Comparator.comparing(Produto::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Produto editar(UsuarioAutenticado usuario, UUID produtoId, String nome, double preco, CategoriaProduto categoria, String descricaoIngredientes, boolean disponivel, String imagem) {
        UUID estabelecimentoId = obterEstabelecimentoId(usuario);
        obterProduto(estabelecimentoId, produtoId);
        Produto atualizado = new Produto(
                produtoId,
                estabelecimentoId,
                nome,
                preco,
                categoria,
                descricaoIngredientes,
                disponivel,
                imagem
        );
        return produtoRepository.save(atualizado);
    }

    public Produto alterarDisponibilidade(UsuarioAutenticado usuario, UUID produtoId, boolean disponivel) {
        UUID estabelecimentoId = obterEstabelecimentoId(usuario);
        Produto atual = obterProduto(estabelecimentoId, produtoId);
        Produto atualizado = new Produto(
                atual.id(),
                atual.estabelecimentoId(),
                atual.nome(),
                atual.preco(),
                atual.categoria(),
                atual.descricaoIngredientes(),
                disponivel,
                atual.imagem()
        );
        return produtoRepository.save(atualizado);
    }

    public void excluir(UsuarioAutenticado usuario, UUID produtoId) {
        UUID estabelecimentoId = obterEstabelecimentoId(usuario);
        obterProduto(estabelecimentoId, produtoId);
        produtoRepository.deleteByEstabelecimentoIdAndId(estabelecimentoId, produtoId);
    }

    public CardapioPreview visualizarPreview(UsuarioAutenticado usuario) {
        UUID estabelecimentoId = obterEstabelecimentoId(usuario);
        Menu menu = menuRepository.findByEstabelecimentoId(estabelecimentoId)
                .orElseThrow(() -> new NotFoundException("Cardápio não encontrado para o estabelecimento"));
        List<Produto> produtos = produtoRepository.findByEstabelecimentoId(estabelecimentoId);
        return new CardapioPreview(menu.id(), estabelecimentoId, produtos);
    }

    private Produto obterProduto(UUID estabelecimentoId, UUID produtoId) {
        return produtoRepository.findByEstabelecimentoIdAndId(estabelecimentoId, produtoId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
    }

    private void validarMenuExistente(UUID estabelecimentoId) {
        if (!menuRepository.existsByEstabelecimentoId(estabelecimentoId)) {
            throw new NotFoundException("Cardápio não encontrado para o estabelecimento");
        }
    }

    private UUID obterEstabelecimentoId(UsuarioAutenticado usuario) {
        if (usuario.estabelecimentoId() == null) {
            throw new NotFoundException("Usuário sem estabelecimento vinculado");
        }
        return usuario.estabelecimentoId();
    }

    public record CardapioPreview(UUID cardapioId, UUID estabelecimentoId, List<Produto> produtos) {
    }
}
