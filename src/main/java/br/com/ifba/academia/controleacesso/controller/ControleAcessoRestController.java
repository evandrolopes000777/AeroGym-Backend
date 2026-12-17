package br.com.ifba.academia.controleacesso.controller;

import br.com.ifba.academia.controleacesso.dto.ControleAcessoGetResponseDto;
import br.com.ifba.academia.controleacesso.service.ControleAcessoIService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/controle-acesso")
public class ControleAcessoRestController {
    private final ControleAcessoIService controleAcessoService;
    public ControleAcessoRestController(ControleAcessoIService controleAcessoService) {
        this.controleAcessoService = controleAcessoService;
    }

    @GetMapping("/aluno/{alunoId}")
    public ControleAcessoGetResponseDto validarAcesso(@PathVariable Long alunoId) {
        String mensagem = controleAcessoService.validarAcesso(alunoId);
        return new ControleAcessoGetResponseDto(alunoId, "ACESSO LIBERADO".equals(mensagem), mensagem);
    }
}
