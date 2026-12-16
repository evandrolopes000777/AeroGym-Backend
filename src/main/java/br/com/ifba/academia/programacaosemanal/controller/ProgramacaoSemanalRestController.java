package br.com.ifba.academia.programacaosemanal.controller;

import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalGetResponseDto;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalPutRequestDto;
import br.com.ifba.academia.programacaosemanal.service.ProgramacaoSemanalIService;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/programacoes-semanais")
public class ProgramacaoSemanalRestController {
    private final ProgramacaoSemanalIService programacaoService;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public ProgramacaoSemanalRestController(ProgramacaoSemanalIService programacaoService,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.programacaoService = programacaoService;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto buscarPorAluno(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, alunoId);
        return programacaoService.buscarPorAluno(alunoId);
    }

    @PutMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto salvar(@PathVariable Long alunoId,
            @Valid @RequestBody ProgramacaoSemanalPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        return programacaoService.salvar(alunoId, requisicao);
    }
}
