package br.com.ifba.academia.usuario.service;

import br.com.ifba.academia.usuario.entity.Usuario;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessaoAutenticacaoService {
    private final ConcurrentMap<String, Sessao> sessoes = new ConcurrentHashMap<>();

    public String criar(Usuario usuario) {
        String token = UUID.randomUUID().toString();
        sessoes.put(token, new Sessao(usuario.getId(), usuario.getPerfil()));
        return token;
    }

    public void exigirAdministrador(String authorization) {
        Sessao sessao = obterSessao(authorization);
        if (!"ADMIN".equalsIgnoreCase(sessao.perfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito a administradores.");
        }
    }

    public void exigirSessaoValida(String authorization) {
        obterSessao(authorization);
    }

    public Long obterUsuarioId(String authorization) {
        return obterSessao(authorization).usuarioId();
    }

    public boolean ehAdministrador(String authorization) {
        return "ADMIN".equalsIgnoreCase(obterSessao(authorization).perfil());
    }

    public void revogar(String authorization) {
        String token = extrairToken(authorization);
        sessoes.remove(token);
    }

    private Sessao obterSessao(String authorization) {
        String token = extrairToken(authorization);
        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida. Faça login novamente.");
        }
        return sessao;
    }

    private String extrairToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária.");
        }
        return authorization.substring(7).trim();
    }

    private record Sessao(Long usuarioId, String perfil) { }
}

