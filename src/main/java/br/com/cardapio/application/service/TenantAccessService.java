package br.com.cardapio.application.service;

import br.com.cardapio.domain.exception.AccessDeniedException;
import br.com.cardapio.infrastructure.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TenantAccessService {
    public void garantirMesmoEstabelecimento(UsuarioAutenticado usuarioAtual, UUID estabelecimentoId) {
        if (usuarioAtual.estabelecimentoId() == null || !usuarioAtual.estabelecimentoId().equals(estabelecimentoId)) {
            throw new AccessDeniedException("Acesso cruzado entre estabelecimentos não permitido");
        }
    }
}
