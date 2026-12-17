package br.com.ifba.academia.usuario.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.ifba.academia.usuario.entity.SessaoAutenticacao;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.usuario.repository.SessaoAutenticacaoRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TesteSessaoAutenticacaoService {
    @Mock private SessaoAutenticacaoRepository sessoes;
    private SessaoAutenticacaoService sessaoService;

    @BeforeEach
    void setUp() {
        sessaoService = new SessaoAutenticacaoService(
                sessoes, new UsuarioAutorizacaoService(), Duration.ofHours(1));
    }

    @Test
    void rejeitaEApagaSessaoExpirada() {
        SessaoAutenticacao sessaoExpirada = new SessaoAutenticacao();
        sessaoExpirada.setExpiraEm(Instant.now().minusSeconds(1));
        when(sessoes.findByTokenHash(anyString())).thenReturn(Optional.of(sessaoExpirada));

        assertThrows(UnauthorizedException.class, () -> sessaoService.autenticar("token-expirado"));
        verify(sessoes).delete(sessaoExpirada);
    }

    @Test
    void criaSessaoComValidadeConfigurada() {
        SessaoAutenticacaoService servicoComValidade = new SessaoAutenticacaoService(
                sessoes, new UsuarioAutorizacaoService(), Duration.ofHours(2));
        Usuario usuario = new Usuario();
        Instant antes = Instant.now().plus(Duration.ofHours(2));

        servicoComValidade.criar(usuario);

        ArgumentCaptor<SessaoAutenticacao> captor = ArgumentCaptor.forClass(SessaoAutenticacao.class);
        verify(sessoes).save(captor.capture());
        assertTrue(captor.getValue().getExpiraEm().isAfter(antes.minusSeconds(2)));
        assertTrue(captor.getValue().getExpiraEm().isBefore(Instant.now().plus(Duration.ofHours(2)).plusSeconds(2)));
    }
}
