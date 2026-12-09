package br.com.cardapio.application.service;

import br.com.cardapio.application.port.out.MenuRepositoryPort;
import br.com.cardapio.application.port.out.ProdutoRepositoryPort;
import br.com.cardapio.domain.model.CategoriaProduto;
import br.com.cardapio.domain.exception.NotFoundException;
import br.com.cardapio.domain.model.Menu;
import br.com.cardapio.domain.model.Produto;
import br.com.cardapio.domain.model.UserRole;
import br.com.cardapio.infrastructure.security.UsuarioAutenticado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoAdminServiceTest {

    @Mock
    private ProdutoRepositoryPort produtoRepository;

    @Mock
    private MenuRepositoryPort menuRepository;

    @InjectMocks
    private ProdutoAdminService service;

    @Test
    void cadastrar_deveSalvarProdutoQuandoMenuExiste() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        when(menuRepository.existsByEstabelecimentoId(usuario.estabelecimentoId())).thenReturn(true);
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = service.cadastrar(
                usuario,
                "Pizza",
                49.90,
                CategoriaProduto.LANCHES,
                "Massa, molho e queijo",
                true,
                "https://img/pizza.jpg"
        );

        assertThat(resultado.preco()).isEqualTo(49.90);
        assertThat(resultado.categoria()).isEqualTo(CategoriaProduto.LANCHES);
        assertThat(resultado.nome()).isEqualTo("Pizza");
        verify(menuRepository).existsByEstabelecimentoId(usuario.estabelecimentoId());
        verify(produtoRepository).save(any(Produto.class));
    }

    @Test
    void cadastrar_deveFalharQuandoMenuNaoExiste() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        when(menuRepository.existsByEstabelecimentoId(usuario.estabelecimentoId())).thenReturn(false);

        assertThatThrownBy(() -> service.cadastrar(
                usuario,
                "Pizza",
                49.90,
                CategoriaProduto.LANCHES,
                "Massa",
                true,
                "https://img/pizza.jpg"
        )).isInstanceOf(NotFoundException.class)
                .hasMessage("Cardápio não encontrado para o estabelecimento");

        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void editar_deveSalvarProdutoAtualizadoQuandoExiste() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        UUID produtoId = UUID.randomUUID();
        Produto existente = new Produto(
                produtoId,
                usuario.estabelecimentoId(),
                "Produto antigo",
                10.00,
                CategoriaProduto.SOBREMESAS,
                "Desc antiga",
                true,
                "https://img/old.jpg"
        );
        when(produtoRepository.findByEstabelecimentoIdAndId(usuario.estabelecimentoId(), produtoId))
                .thenReturn(Optional.of(existente));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = service.editar(
                usuario,
                produtoId,
                "Produto novo",
                29.90,
                CategoriaProduto.PRATOS_PRINCIPAIS,
                "Desc nova",
                false,
                "https://img/new.jpg"
        );

        assertThat(resultado.id()).isEqualTo(produtoId);
        assertThat(resultado.nome()).isEqualTo("Produto novo");
        assertThat(resultado.preco()).isEqualTo(29.90);
        assertThat(resultado.categoria()).isEqualTo(CategoriaProduto.PRATOS_PRINCIPAIS);
        assertThat(resultado.disponivel()).isFalse();
    }

    @Test
    void alterarDisponibilidade_devePreservarPrecoENome() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        UUID produtoId = UUID.randomUUID();
        Produto atual = new Produto(
                produtoId,
                usuario.estabelecimentoId(),
                "Suco",
                12.50,
                CategoriaProduto.SUCOS,
                "Laranja",
                true,
                "https://img/suco.jpg"
        );
        when(produtoRepository.findByEstabelecimentoIdAndId(usuario.estabelecimentoId(), produtoId))
                .thenReturn(Optional.of(atual));
        when(produtoRepository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produto resultado = service.alterarDisponibilidade(usuario, produtoId, false);

        assertThat(resultado.preco()).isEqualTo(12.50);
        assertThat(resultado.categoria()).isEqualTo(CategoriaProduto.SUCOS);
        assertThat(resultado.nome()).isEqualTo("Suco");
        assertThat(resultado.disponivel()).isFalse();
    }

    @Test
    void excluir_deveChamarDeleteNoRepositorio() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        UUID produtoId = UUID.randomUUID();
        Produto existente = new Produto(
                produtoId,
                usuario.estabelecimentoId(),
                "Brownie",
                9.99,
                CategoriaProduto.SOBREMESAS,
                "Chocolate",
                true,
                "https://img/brownie.jpg"
        );
        when(produtoRepository.findByEstabelecimentoIdAndId(usuario.estabelecimentoId(), produtoId))
                .thenReturn(Optional.of(existente));

        service.excluir(usuario, produtoId);

        verify(produtoRepository).deleteByEstabelecimentoIdAndId(usuario.estabelecimentoId(), produtoId);
    }

    @Test
    void visualizarPreview_deveRetornarMenuEProdutos() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        UUID menuId = UUID.randomUUID();
        Menu menu = new Menu(menuId, usuario.estabelecimentoId());
        List<Produto> produtos = List.of(
                new Produto(UUID.randomUUID(), usuario.estabelecimentoId(), "Hamburguer", 32.90, CategoriaProduto.LANCHES, "Pao e carne", true, "https://img/1.jpg"),
                new Produto(UUID.randomUUID(), usuario.estabelecimentoId(), "Batata", 18.90, CategoriaProduto.LANCHES, "Batata frita", true, "https://img/2.jpg")
        );
        when(menuRepository.findByEstabelecimentoId(usuario.estabelecimentoId())).thenReturn(Optional.of(menu));
        when(produtoRepository.findByEstabelecimentoId(usuario.estabelecimentoId())).thenReturn(produtos);

        ProdutoAdminService.CardapioPreview preview = service.visualizarPreview(usuario);

        assertThat(preview.cardapioId()).isEqualTo(menuId);
        assertThat(preview.estabelecimentoId()).isEqualTo(usuario.estabelecimentoId());
        assertThat(preview.produtos()).hasSize(2);
    }

    @Test
    void listar_deveRetornarProdutosEmOrdemAlfabetica() {
        UsuarioAutenticado usuario = usuarioComEstabelecimento();
        List<Produto> produtos = List.of(
                new Produto(UUID.randomUUID(), usuario.estabelecimentoId(), "Zaatar", 20.00, CategoriaProduto.SALGADOS, "Tempero", true, "https://img/1.jpg"),
                new Produto(UUID.randomUUID(), usuario.estabelecimentoId(), "abacaxi", 15.00, CategoriaProduto.DOCES, "Fruta", true, "https://img/2.jpg"),
                new Produto(UUID.randomUUID(), usuario.estabelecimentoId(), "Bolo", 25.00, CategoriaProduto.DOCES, "Chocolate", true, "https://img/3.jpg")
        );
        when(produtoRepository.findByEstabelecimentoId(usuario.estabelecimentoId())).thenReturn(produtos);

        List<Produto> resultado = service.listar(usuario);

        ArgumentCaptor<UUID> captor = ArgumentCaptor.forClass(UUID.class);
        verify(produtoRepository).findByEstabelecimentoId(captor.capture());
        assertThat(captor.getValue()).isEqualTo(usuario.estabelecimentoId());
        assertThat(resultado).extracting(Produto::nome).containsExactly("abacaxi", "Bolo", "Zaatar");
    }

    @Test
    void cadastrar_deveFalharQuandoUsuarioSemEstabelecimento() {
        UsuarioAutenticado usuario = new UsuarioAutenticado(
                UUID.randomUUID(),
                "admin@cardapio.local",
                UserRole.ADMIN_CARDAPIO,
                null,
                Set.of()
        );

        assertThatThrownBy(() -> service.cadastrar(
                usuario,
                "Pizza",
                49.90,
                CategoriaProduto.LANCHES,
                "Massa",
                true,
                "https://img/pizza.jpg"
        )).isInstanceOf(NotFoundException.class)
                .hasMessage("Usuário sem estabelecimento vinculado");

        verify(menuRepository, never()).existsByEstabelecimentoId(any(UUID.class));
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    private UsuarioAutenticado usuarioComEstabelecimento() {
        return new UsuarioAutenticado(
                UUID.randomUUID(),
                "admin@cardapio.local",
                UserRole.ADMIN_CARDAPIO,
                UUID.randomUUID(),
                Set.of("MENU_EDIT")
        );
    }
}
