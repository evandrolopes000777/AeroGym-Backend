package br.com.ifba.academia.programacaosemanal.controller;

import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalGetResponseDto;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalPutRequestDto;
import br.com.ifba.academia.programacaosemanal.service.ProgramacaoSemanalIService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/programacoes-semanais")
public class ProgramacaoSemanalRestController {
    private final ProgramacaoSemanalIService programacaoService;
    public ProgramacaoSemanalRestController(ProgramacaoSemanalIService programacaoService) {
        this.programacaoService = programacaoService;
    }

    @GetMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto buscarPorAluno(@PathVariable Long alunoId) {
        return programacaoService.buscarPorAluno(alunoId);
    }

    @PutMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto salvar(@PathVariable Long alunoId,
            @Valid @RequestBody ProgramacaoSemanalPutRequestDto requisicao) {
        return programacaoService.salvar(alunoId, requisicao);
    }
}
