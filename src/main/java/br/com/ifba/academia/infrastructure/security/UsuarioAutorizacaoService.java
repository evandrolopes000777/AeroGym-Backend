package br.com.ifba.academia.infrastructure.security;

import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.usuario.entity.Perfil;
import java.util.Objects;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioAutorizacaoService {
    public UsuarioAutenticado usuarioAtual() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            throw new UnauthorizedException("Autenticação necessária.");
        }
        return usuario;
    }

    public void exigirAcessoAoAluno(Long alunoId) {
        UsuarioAutenticado usuario = usuarioAtual();
        if (Perfil.ADMIN.equals(usuario.perfil())) {
            return;
        }
        if (!Perfil.ALUNO.equals(usuario.perfil()) || !Objects.equals(usuario.pessoaId(), alunoId)) {
            throw new AccessDeniedException("Acesso restrito aos próprios dados.");
        }
    }

    public void exigirOutroUsuario(Long usuarioId) {
        if (Objects.equals(usuarioAtual().usuarioId(), usuarioId)) {
            throw new ConflictException("Não é possível desativar a própria conta administrativa.");
        }
    }

    public void exigirOutraPessoa(Long pessoaId) {
        if (Objects.equals(usuarioAtual().pessoaId(), pessoaId)) {
            throw new ConflictException("Não é possível desativar a própria pessoa administradora.");
        }
    }
}
