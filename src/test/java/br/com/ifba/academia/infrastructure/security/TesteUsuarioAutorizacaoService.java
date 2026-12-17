package br.com.ifba.academia.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ifba.academia.infrastructure.exception.ApiExceptionHandler;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.usuario.entity.Perfil;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;

class TesteUsuarioAutorizacaoService {
    private final UsuarioAutorizacaoService autorizacaoService = new UsuarioAutorizacaoService();

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void alunoPodeAcessarOsPropriosDadosMasNaoOsDeOutroAluno() {
        autenticar(3L, 22L, Perfil.ALUNO);

        assertDoesNotThrow(() -> autorizacaoService.exigirAcessoAoAluno(22L));
        assertThrows(AccessDeniedException.class, () -> autorizacaoService.exigirAcessoAoAluno(23L));
    }

    @Test
    void administradorPodeAcessarDadosDeQualquerAluno() {
        autenticar(1L, 7L, Perfil.ADMIN);

        assertDoesNotThrow(() -> autorizacaoService.exigirAcessoAoAluno(22L));
    }

    @Test
    void faltaDeAutenticacaoERecusada() {
        assertThrows(UnauthorizedException.class, () -> autorizacaoService.exigirAcessoAoAluno(22L));
    }

    @Test
    void usuarioNaoPodeDesativarSuaPropriaConta() {
        autenticar(3L, 22L, Perfil.ALUNO);

        assertThrows(ConflictException.class, () -> autorizacaoService.exigirOutroUsuario(3L));
    }

    @Test
    void acessoNegadoProduzRespostaHttp403() {
        var resposta = new ApiExceptionHandler().tratarAcessoNegado(
                new AccessDeniedException("Acesso restrito."),
                new MockHttpServletRequest("GET", "/api/pagamentos/1"));

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
    }

    private void autenticar(Long usuarioId, Long pessoaId, String perfil) {
        var principal = new UsuarioAutenticado(usuarioId, pessoaId, perfil, "hash");
        var autenticacao = UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(autenticacao);
    }
}
