package br.com.ifba.academia.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class TesteFiltroTokenAutenticacao {
    @Mock private SessaoAutenticacaoService sessaoService;

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokenValidoPreencheAutenticacaoComPerfilDoUsuario() throws Exception {
        UsuarioAutenticado usuario = new UsuarioAutenticado(7L, 22L, "ALUNO", "hash");
        when(sessaoService.autenticar("token-valido")).thenReturn(usuario);
        MockHttpServletRequest requisicao = new MockHttpServletRequest("GET", "/api/usuarios");
        requisicao.addHeader("Authorization", "Bearer token-valido");

        new FiltroTokenAutenticacao(sessaoService).doFilter(
                requisicao, new MockHttpServletResponse(), (request, response) -> {
                    var autenticacao = SecurityContextHolder.getContext().getAuthentication();
                    assertEquals(usuario, autenticacao.getPrincipal());
                    assertEquals("ROLE_ALUNO", autenticacao.getAuthorities().iterator().next().getAuthority());
                });
    }

    @Test
    void tokenInvalidoSegueSemAutenticacao() throws Exception {
        when(sessaoService.autenticar("token-invalido"))
                .thenThrow(new UnauthorizedException("Sessão inválida."));
        MockHttpServletRequest requisicao = new MockHttpServletRequest("GET", "/api/usuarios");
        requisicao.addHeader("Authorization", "Bearer token-invalido");

        new FiltroTokenAutenticacao(sessaoService).doFilter(
                requisicao, new MockHttpServletResponse(), (FilterChain) (request, response) ->
                        assertNull(SecurityContextHolder.getContext().getAuthentication()));
    }
}
