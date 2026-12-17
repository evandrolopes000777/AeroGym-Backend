package br.com.ifba.academia.infrastructure.security;

import br.com.ifba.academia.infrastructure.exception.UnauthorizedException;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class FiltroTokenAutenticacao extends OncePerRequestFilter {
    private final SessaoAutenticacaoService sessaoService;

    public FiltroTokenAutenticacao(SessaoAutenticacaoService sessaoService) {
        this.sessaoService = sessaoService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String autorizacao = request.getHeader("Authorization");
        if (autorizacao != null && autorizacao.startsWith("Bearer ")) {
            String token = autorizacao.substring(7).trim();
            try {
                UsuarioAutenticado usuario = sessaoService.autenticar(token);
                var autoridade = new SimpleGrantedAuthority("ROLE_" + usuario.perfil());
                var autenticacao = UsernamePasswordAuthenticationToken.authenticated(
                        usuario, null, List.of(autoridade));
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (UnauthorizedException excecao) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
