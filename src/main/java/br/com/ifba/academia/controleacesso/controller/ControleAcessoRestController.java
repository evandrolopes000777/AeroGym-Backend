package br.com.ifba.academia.controleacesso.controller;

import br.com.ifba.academia.controleacesso.dto.ControleAcessoGetResponseDto;
import br.com.ifba.academia.controleacesso.service.ControleAcessoIService;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/controle-acesso")
public class ControleAcessoRestController {
    private final ControleAcessoIService controleAcessoService;
    private final UsuarioIService usuarioService;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public ControleAcessoRestController(ControleAcessoIService controleAcessoService,
            UsuarioIService usuarioService, SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.controleAcessoService = controleAcessoService;
        this.usuarioService = usuarioService;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping("/aluno/{alunoId}")
    public ControleAcessoGetResponseDto validarAcesso(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        if (!sessaoAutenticacaoService.ehAdministrador(autorizacao)) {
            Usuario usuario = usuarioService.findById(sessaoAutenticacaoService.obterUsuarioId(autorizacao));
            if (usuario.getPessoa() == null || !Objects.equals(usuario.getPessoa().getId(), alunoId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito aos próprios dados.");
            }
        }
        String mensagem = controleAcessoService.validarAcesso(alunoId);
        return new ControleAcessoGetResponseDto(alunoId, "ACESSO LIBERADO".equals(mensagem), mensagem);
    }
}
