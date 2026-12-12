package br.com.ifba.academia.programacaosemanal.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.programacaosemanal.entity.DiaProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.entity.DiaSemana;
import br.com.ifba.academia.programacaosemanal.entity.ProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.repository.ProgramacaoSemanalRepository;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramacaoSemanalService implements ProgramacaoSemanalIService {

    private final ProgramacaoSemanalRepository programacaoRepository;

    public ProgramacaoSemanalService(ProgramacaoSemanalRepository programacaoRepository) {
        this.programacaoRepository = programacaoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProgramacaoSemanal> findByAlunoId(Long alunoId) {
        return programacaoRepository.findByAlunoId(alunoId);
    }

    @Override
    @Transactional
    public ProgramacaoSemanal salvar(Pessoa aluno, List<DiaProgramacaoSemanal> dias) {
        if (aluno == null || aluno.getId() == null) {
            throw new IllegalArgumentException("Informe um aluno válido para montar a semana.");
        }
        if (dias == null || dias.size() != DiaSemana.values().length) {
            throw new BusinessException("Informe uma opção para cada dia da semana.");
        }

        EnumSet<DiaSemana> diasInformados = dias.stream()
                .map(DiaProgramacaoSemanal::getDiaSemana)
                .filter(dia -> dia != null)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DiaSemana.class)));
        if (diasInformados.size() != DiaSemana.values().length) {
            throw new BusinessException("Cada dia da semana deve aparecer uma única vez.");
        }

        ProgramacaoSemanal programacao = programacaoRepository.findByAlunoId(aluno.getId())
                .orElseGet(() -> {
                    ProgramacaoSemanal nova = new ProgramacaoSemanal();
                    nova.setAluno(aluno);
                    return nova;
                });

        Map<DiaSemana, DiaProgramacaoSemanal> diasExistentes = programacao.getDias().stream()
                .collect(Collectors.toMap(DiaProgramacaoSemanal::getDiaSemana, Function.identity()));
        for (DiaProgramacaoSemanal diaRecebido : dias) {
            DiaProgramacaoSemanal diaSalvo = diasExistentes.get(diaRecebido.getDiaSemana());
            if (diaSalvo == null) {
                diaSalvo = new DiaProgramacaoSemanal();
                diaSalvo.setProgramacaoSemanal(programacao);
                programacao.getDias().add(diaSalvo);
            }
            diaSalvo.setDiaSemana(diaRecebido.getDiaSemana());
            diaSalvo.setFichaTreino(diaRecebido.getFichaTreino());
        }
        programacao.setAluno(aluno);
        return programacaoRepository.save(programacao);
    }
}
