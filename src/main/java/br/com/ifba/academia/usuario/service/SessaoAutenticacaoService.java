package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutenticado;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.TipoPessoa;
import br.com.ifba.academia.usuario.entity.Perfil;
import br.com.ifba.academia.usuario.entity.SessaoAutenticacao;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.repository.SessaoAutenticacaoRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessaoAutenticacaoService {
    private final SessaoAutenticacaoRepository sessoes;
    private final UsuarioAutorizacaoService usuarioAutorizacaoService;
    private final Duration duracaoSessao;

    @Autowired
    public SessaoAutenticacaoService(SessaoAutenticacaoRepository sessoes,
            UsuarioAutorizacaoService usuarioAutorizacaoService,
            @Value("${aerogym.session.ttl:PT12H}") Duration duracaoSessao) {
        this.sessoes = sessoes;
        this.usuarioAutorizacaoService = usuarioAutorizacaoService;
        if (duracaoSessao.isZero() || duracaoSessao.isNegative()) {
            throw new IllegalArgumentException("O prazo de validade da sessão deve ser positivo.");
        }
        this.duracaoSessao = duracaoSessao;
    }

    public SessaoAutenticacaoService(SessaoAutenticacaoRepository sessoes) {
        this(sessoes, new UsuarioAutorizacaoService(), Duration.ofHours(12));
    }

    @Transactional
    public String criar(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        sessoes.save(new SessaoAutenticacao(hashToken(token), usuario, Instant.now().plus(duracaoSessao)));
        return token;
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public UsuarioAutenticado autenticar(String token) {
        if (token == null || token.isBlank()) {
            throw sessaoInvalida();
        }
        String tokenHash = hashToken(token);
        SessaoAutenticacao sessao = sessoes.findByTokenHash(tokenHash)
                .orElseThrow(this::sessaoInvalida);
        if (sessao.getExpiraEm() == null || !sessao.getExpiraEm().isAfter(Instant.now())) {
            sessoes.delete(sessao);
            throw sessaoInvalida();
        }

        Usuario usuario = sessao.getUsuario();
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())
                || usuario.getPessoa() == null || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())
                || usuario.getPerfil() == null || usuario.getPerfil().getNome() == null) {
            sessoes.delete(sessao);
            throw sessaoInvalida();
        }

        String perfil = usuario.getPerfil().getNome();
        boolean perfilCondizente = Perfil.ALUNO.equals(perfil)
                ? usuario.getPessoa() instanceof Aluno
                : Perfil.ADMIN.equals(perfil)
                        && usuario.getPessoa().getTipoPessoa() == TipoPessoa.ADMINISTRADOR;
        if (!perfilCondizente) {
            sessoes.delete(sessao);
            throw sessaoInvalida();
        }
        return new UsuarioAutenticado(usuario.getId(), usuario.getPessoa().getId(), perfil, tokenHash);
    }

    @Transactional
    public void revogarSessaoAtual() {
        UsuarioAutenticado usuario = usuarioAutorizacaoService.usuarioAtual();
        sessoes.deleteByTokenHash(usuario.tokenHash());
    }

    @Transactional
    public void revogarTodasDoUsuario(Long usuarioId) {
        if (usuarioId != null) {
            sessoes.deleteByUsuarioId(usuarioId);
        }
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException excecao) {
            throw new IllegalStateException("SHA-256 não está disponível.", excecao);
        }
    }

    private UnauthorizedException sessaoInvalida() {
        return new UnauthorizedException("Sessão inválida. Autentique-se novamente.");
    }
}
