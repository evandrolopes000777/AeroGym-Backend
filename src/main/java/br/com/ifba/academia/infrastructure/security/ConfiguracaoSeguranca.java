package br.com.ifba.academia.infrastructure.security;

import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import java.io.IOException;
import java.time.Instant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class ConfiguracaoSeguranca {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessaoAutenticacaoService sessaoService)
            throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(config -> config
                        .authenticationEntryPoint((request, response, excecao) -> escreverErro(
                                request, response, HttpStatus.UNAUTHORIZED, "Autenticação necessária."))
                        .accessDeniedHandler((request, response, excecao) -> escreverErro(
                                request, response, HttpStatus.FORBIDDEN, "Acesso não autorizado.")))
                .authorizeHttpRequests(autorizacao -> autorizacao
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios/autenticar",
                                "/api/usuarios/recuperacao-senha/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/sessao").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/planos/**", "/api/exercicios/**",
                                "/api/planos-alunos/aluno/**", "/api/planos-alunos/*",
                                "/api/pagamentos/aluno/**", "/api/pagamentos/*",
                                "/api/controle-acesso/aluno/**", "/api/fichas-treino/aluno/**",
                                "/api/fichas-treino/*", "/api/programacoes-semanais/aluno/**").authenticated()
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .addFilterBefore(new FiltroTokenAutenticacao(sessaoService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void escreverErro(HttpServletRequest request, HttpServletResponse response,
            HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        String path = escaparJson(request.getRequestURI());
        String texto = escaparJson(mensagem);
        response.getWriter().write("{\"timestamp\":\"" + Instant.now()
                + "\",\"status\":" + status.value()
                + ",\"error\":\"" + status.getReasonPhrase()
                + "\",\"mensagem\":\"" + texto
                + "\",\"path\":\"" + path + "\"}");
    }

    private String escaparJson(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }
}
