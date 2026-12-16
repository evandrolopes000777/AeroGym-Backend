package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.usuario.entity.RecuperacaoSenha;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.repository.RecuperacaoSenhaRepository;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperacaoSenhaService implements RecuperacaoSenhaIService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final String MENSAGEM_CODIGO_INVALIDO = "Código inválido ou expirado. Solicite um novo código.";
    private static final String MENSAGEM_TOKEN_INVALIDO = "A autorização para redefinir a senha é inválida ou expirou.";

    private final UsuarioRepository usuarios;
    private final RecuperacaoSenhaRepository recuperacoes;
    private final UsuarioIService usuarioService;
    private final EnvioEmailService envioEmailService;
    private final PasswordEncoder codificadorSenha;
    private final Duration validadeCodigo;
    private final Duration intervaloEnvio;
    private final Duration validadeToken;
    private final int tentativasMaximas;

    public RecuperacaoSenhaService(UsuarioRepository usuarios, RecuperacaoSenhaRepository recuperacoes,
            UsuarioIService usuarioService, EnvioEmailService envioEmailService, PasswordEncoder codificadorSenha,
            @Value("${aerogym.recuperacao-senha.codigo-ttl:PT10M}") Duration validadeCodigo,
            @Value("${aerogym.recuperacao-senha.intervalo-envio:PT1M}") Duration intervaloEnvio,
            @Value("${aerogym.recuperacao-senha.token-ttl:PT10M}") Duration validadeToken,
            @Value("${aerogym.recuperacao-senha.tentativas-maximas:5}") int tentativasMaximas) {
        this.usuarios = usuarios;
        this.recuperacoes = recuperacoes;
        this.usuarioService = usuarioService;
        this.envioEmailService = envioEmailService;
        this.codificadorSenha = codificadorSenha;
        this.validadeCodigo = exigirDuracaoPositiva(validadeCodigo, "A validade do código");
        this.intervaloEnvio = exigirDuracaoPositiva(intervaloEnvio, "O intervalo entre envios");
        this.validadeToken = exigirDuracaoPositiva(validadeToken, "A validade do token");
        if (tentativasMaximas < 1) {
            throw new IllegalArgumentException("O limite de tentativas de recuperação deve ser positivo.");
        }
        this.tentativasMaximas = tentativasMaximas;
    }

    @Override
    @Transactional
    public void solicitarCodigo(String email) {
        String emailNormalizado = normalizarEmail(email);
        Usuario usuario = usuarios.findByEmailForUpdate(emailNormalizado).orElse(null);
        if (!contaAtiva(usuario)) {
            return;
        }

        Instant agora = Instant.now();
        RecuperacaoSenha recuperacao = recuperacoes.findByUsuarioIdForUpdate(usuario.getId()).orElse(null);
        if (recuperacao != null && recuperacao.getSolicitadoEm() != null
                && recuperacao.getSolicitadoEm().plus(intervaloEnvio).isAfter(agora)) {
            return;
        }
        if (recuperacao == null) {
            recuperacao = new RecuperacaoSenha();
            recuperacao.setUsuario(usuario);
        }

        String codigo = gerarCodigo();
        recuperacao.setCodigoHash(codificadorSenha.encode(codigo));
        recuperacao.setSolicitadoEm(agora);
        recuperacao.setCodigoExpiraEm(agora.plus(validadeCodigo));
        recuperacao.setTentativas(0);
        recuperacao.setTokenRedefinicaoHash(null);
        recuperacao.setTokenExpiraEm(null);
        recuperacoes.save(recuperacao);

        try {
            envioEmailService.enviarCodigoRecuperacao(usuario.getEmail(), codigo, validadeCodigo);
        } catch (MailException excecao) {
            recuperacao.setCodigoHash(null);
            recuperacao.setCodigoExpiraEm(agora);
            recuperacoes.save(recuperacao);
            LOGGER.warn("Não foi possível enviar o código de recuperação para a conta {}.", usuario.getId());
        }
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public String validarCodigo(String email, String codigo) {
        String emailNormalizado = normalizarEmail(email);
        Usuario usuario = usuarios.findByEmailForUpdate(emailNormalizado).orElse(null);
        if (!contaAtiva(usuario)) {
            throw codigoInvalido();
        }
        RecuperacaoSenha recuperacao = recuperacoes.findByUsuarioIdForUpdate(usuario.getId())
                .orElseThrow(this::codigoInvalido);
        Instant agora = Instant.now();
        if (recuperacao.getCodigoHash() == null || recuperacao.getCodigoExpiraEm() == null
                || !recuperacao.getCodigoExpiraEm().isAfter(agora)
                || recuperacao.getTentativas() >= tentativasMaximas) {
            if (recuperacao.getCodigoHash() != null) {
                recuperacao.setCodigoHash(null);
                recuperacao.setCodigoExpiraEm(agora);
                recuperacoes.save(recuperacao);
            }
            throw codigoInvalido();
        }

        if (!codificadorSenha.matches(codigo, recuperacao.getCodigoHash())) {
            int tentativas = recuperacao.getTentativas() + 1;
            recuperacao.setTentativas(tentativas);
            if (tentativas >= tentativasMaximas) {
                recuperacao.setCodigoHash(null);
                recuperacao.setCodigoExpiraEm(agora);
            }
            recuperacoes.save(recuperacao);
            throw codigoInvalido();
        }

        String tokenRedefinicao = gerarToken();
        recuperacao.setCodigoHash(null);
        recuperacao.setCodigoExpiraEm(agora);
        recuperacao.setTokenRedefinicaoHash(hashToken(tokenRedefinicao));
        recuperacao.setTokenExpiraEm(agora.plus(validadeToken));
        recuperacoes.save(recuperacao);
        return tokenRedefinicao;
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public void redefinirSenha(String tokenRedefinicao, String novaSenha) {
        String tokenHash = hashToken(tokenRedefinicao);
        RecuperacaoSenha recuperacaoInicial = recuperacoes.findByTokenRedefinicaoHash(tokenHash)
                .orElseThrow(this::tokenInvalido);
        Long usuarioId = recuperacaoInicial.getUsuario().getId();
        Usuario usuario = usuarios.findByIdForUpdate(usuarioId).orElseThrow(this::tokenInvalido);
        RecuperacaoSenha recuperacao = recuperacoes.findByTokenRedefinicaoHashForUpdate(tokenHash)
                .orElseThrow(this::tokenInvalido);
        if (!usuarioId.equals(recuperacao.getUsuario().getId())) {
            throw tokenInvalido();
        }
        Instant agora = Instant.now();
        if (recuperacao.getTokenExpiraEm() == null || !recuperacao.getTokenExpiraEm().isAfter(agora)) {
            recuperacao.setTokenRedefinicaoHash(null);
            recuperacao.setTokenExpiraEm(null);
            recuperacoes.save(recuperacao);
            throw tokenInvalido();
        }

        if (!contaAtiva(usuario)) {
            recuperacoes.delete(recuperacao);
            throw tokenInvalido();
        }

        usuarioService.redefinirSenha(usuario.getId(), novaSenha);
        recuperacoes.delete(recuperacao);
    }

    private boolean contaAtiva(Usuario usuario) {
        Pessoa pessoa = usuario == null ? null : usuario.getPessoa();
        return usuario != null && Boolean.TRUE.equals(usuario.getAtivo())
                && pessoa != null && Boolean.TRUE.equals(pessoa.getAtivo());
    }

    private String gerarCodigo() {
        return String.format(Locale.ROOT, "%06d", ALEATORIO.nextInt(1_000_000));
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException excecao) {
            throw new IllegalStateException("SHA-256 não está disponível.", excecao);
        }
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private BusinessException codigoInvalido() {
        return new BusinessException(MENSAGEM_CODIGO_INVALIDO);
    }

    private BusinessException tokenInvalido() {
        return new BusinessException(MENSAGEM_TOKEN_INVALIDO);
    }

    private Duration exigirDuracaoPositiva(Duration duracao, String descricao) {
        if (duracao == null || duracao.isZero() || duracao.isNegative()) {
            throw new IllegalArgumentException(descricao + " deve ser positiva.");
        }
        return duracao;
    }
}
