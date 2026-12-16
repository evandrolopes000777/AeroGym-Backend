package br.com.ifba.academia.programacaosemanal.service;

import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.programacaosemanal.entity.DiaProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.entity.ProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalGetResponseDto;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalPutRequestDto;
import java.util.List;
import java.util.Optional;

public interface ProgramacaoSemanalIService {

    Optional<ProgramacaoSemanal> findByAlunoId(Long alunoId);

    ProgramacaoSemanal salvar(Aluno aluno, List<DiaProgramacaoSemanal> dias);

    ProgramacaoSemanalGetResponseDto buscarPorAluno(Long alunoId);

    ProgramacaoSemanalGetResponseDto salvar(Long alunoId, ProgramacaoSemanalPutRequestDto requisicao);
}
