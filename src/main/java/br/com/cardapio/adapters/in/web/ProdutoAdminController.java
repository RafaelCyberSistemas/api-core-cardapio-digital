package br.com.cardapio.adapters.in.web;

import br.com.cardapio.adapters.in.web.dto.CardapioPreviewResponse;
import br.com.cardapio.adapters.in.web.dto.CreateProdutoRequest;
import br.com.cardapio.adapters.in.web.dto.ProdutoResponse;
import br.com.cardapio.adapters.in.web.dto.UpdateProdutoDisponibilidadeRequest;
import br.com.cardapio.adapters.in.web.dto.UpdateProdutoRequest;
import br.com.cardapio.application.service.ProdutoAdminService;
import br.com.cardapio.infrastructure.security.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/menu-admin/produtos")
@PreAuthorize("hasRole('ADMIN_CARDAPIO')")
public class ProdutoAdminController {

    private final ProdutoAdminService service;

    public ProdutoAdminController(ProdutoAdminService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponse cadastrar(
            @RequestBody @Valid CreateProdutoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return ProdutoResponse.from(service.cadastrar(
                usuario,
                request.nome(),
                request.preco(),
                request.categoria(),
                request.descricaoIngredientes(),
                request.disponivel(),
                request.imagem()
        ));
    }

    @GetMapping
    public List<ProdutoResponse> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.listar(usuario).stream().map(ProdutoResponse::from).toList();
    }

    @PutMapping("/{produtoId}")
    public ProdutoResponse editar(
            @PathVariable UUID produtoId,
            @RequestBody @Valid UpdateProdutoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return ProdutoResponse.from(service.editar(
                usuario,
                produtoId,
                request.nome(),
                request.preco(),
                request.categoria(),
                request.descricaoIngredientes(),
                request.disponivel(),
                request.imagem()
        ));
    }

    @PatchMapping("/{produtoId}/disponibilidade")
    public ProdutoResponse alterarDisponibilidade(
            @PathVariable UUID produtoId,
            @RequestBody @Valid UpdateProdutoDisponibilidadeRequest request,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {
        return ProdutoResponse.from(service.alterarDisponibilidade(usuario, produtoId, request.disponivel()));
    }

    @DeleteMapping("/{produtoId}")
    public ResponseEntity<Void> excluir(@PathVariable UUID produtoId, @AuthenticationPrincipal UsuarioAutenticado usuario) {
        service.excluir(usuario, produtoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preview")
    public CardapioPreviewResponse visualizarPreview(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return CardapioPreviewResponse.from(service.visualizarPreview(usuario));
    }
}
