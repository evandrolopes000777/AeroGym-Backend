package br.com.ifba.academia.programacaosemanal.service;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.programacaosemanal.entity.DiaProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.entity.ProgramacaoSemanal;
import java.util.List;
import java.util.Optional;

public interface ProgramacaoSemanalIService {

    Optional<ProgramacaoSemanal> findByAlunoId(Long alunoId);

    ProgramacaoSemanal salvar(Pessoa aluno, List<DiaProgramacaoSemanal> dias);
}
