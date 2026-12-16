package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.usuario.entity.SessaoAutenticacao;
import br.com.ifba.academia.usuario.entity.PerfilUsuario;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.pessoa.entity.Aluno;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessaoAutenticacaoService {
    private final SessaoAutenticacaoRepository sessoes;
    private final Duration duracaoSessao;

    @Autowired
    public SessaoAutenticacaoService(SessaoAutenticacaoRepository sessoes,
            @Value("${aerogym.session.ttl:PT12H}") Duration duracaoSessao) {
        this.sessoes = sessoes;
        if (duracaoSessao.isZero() || duracaoSessao.isNegative()) {
            throw new IllegalArgumentException("O prazo de validade da sessão deve ser positivo.");
        }
        this.duracaoSessao = duracaoSessao;
    }

    public SessaoAutenticacaoService(SessaoAutenticacaoRepository sessoes) {
        this(sessoes, Duration.ofHours(12));
    }

    @Transactional
    public String criar(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        sessoes.save(new SessaoAutenticacao(hashToken(token), usuario, Instant.now().plus(duracaoSessao)));
        return token;
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void exigirAdministrador(String authorization) {
        Sessao sessao = obterSessao(authorization);
        if (sessao.perfil() != PerfilUsuario.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito a administradores.");
        }
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void exigirSessaoValida(String authorization) {
        obterSessao(authorization);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Long obterUsuarioId(String authorization) {
        return obterSessao(authorization).usuarioId();
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public Long obterPessoaId(String authorization) {
        return obterSessao(authorization).pessoaId();
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public boolean ehAdministrador(String authorization) {
        return obterSessao(authorization).perfil() == PerfilUsuario.ADMIN;
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void exigirAcessoAoAluno(String authorization, Long alunoId) {
        Sessao sessao = obterSessao(authorization);
        if (sessao.perfil() == PerfilUsuario.ADMIN) {
            return;
        }
        if (sessao.perfil() != PerfilUsuario.ALUNO || !java.util.Objects.equals(sessao.pessoaId(), alunoId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito aos próprios dados.");
        }
    }

    @Transactional
    public void revogar(String authorization) {
        sessoes.deleteByTokenHash(hashToken(extrairToken(authorization)));
    }

    @Transactional
    public void revogarTodasDoUsuario(Long usuarioId) {
        if (usuarioId != null) sessoes.deleteByUsuarioId(usuarioId);
    }

    private Sessao obterSessao(String authorization) {
        String token = extrairToken(authorization);
        SessaoAutenticacao sessao = sessoes.findByTokenHash(hashToken(token))
                .orElseThrow(() -> sessaoInvalida());
        if (sessao.getExpiraEm() == null || !sessao.getExpiraEm().isAfter(Instant.now())) {
            sessoes.delete(sessao);
            throw sessaoInvalida();
        }
        Usuario usuario = sessao.getUsuario();
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())
                || usuario.getPessoa() == null || !Boolean.TRUE.equals(usuario.getPessoa().getAtivo())) {
            sessoes.delete(sessao);
            throw sessaoInvalida();
        }
        if (usuario.getPerfil() == PerfilUsuario.ALUNO && !(usuario.getPessoa() instanceof Aluno)
                || usuario.getPerfil() == PerfilUsuario.ADMIN
                        && !(usuario.getPessoa() instanceof br.com.ifba.academia.pessoa.entity.Administrador)) {
            throw sessaoInvalida();
        }
        return new Sessao(usuario.getId(), usuario.getPerfil(), usuario.getPessoa().getId());
    }

    private String extrairToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        }
        String token = authorization.substring(7).trim();
        if (token.isEmpty()) throw sessaoInvalida();
        return token;
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException excecao) {
            throw new IllegalStateException("SHA-256 não está disponível.", excecao);
        }
    }

    private ResponseStatusException sessaoInvalida() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida. Autentique-se novamente.");
    }

    private record Sessao(Long usuarioId, PerfilUsuario perfil, Long pessoaId) { }
}
