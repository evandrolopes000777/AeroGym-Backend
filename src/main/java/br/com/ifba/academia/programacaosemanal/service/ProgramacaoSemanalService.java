package br.com.ifba.academia.programacaosemanal.service;

import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.service.ExercicioIService;
import br.com.ifba.academia.fichatreino.dto.FichaTreinoGetResponseDto;
import br.com.ifba.academia.fichatreino.dto.ItemFichaRequestDto;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.service.FichaTreinoIService;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.programacaosemanal.dto.DiaProgramacaoSemanalGetResponseDto;
import br.com.ifba.academia.programacaosemanal.dto.DiaProgramacaoSemanalRequestDto;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalGetResponseDto;
import br.com.ifba.academia.programacaosemanal.dto.ProgramacaoSemanalPutRequestDto;
import br.com.ifba.academia.programacaosemanal.dto.TreinoProgramacaoSemanalRequestDto;
import br.com.ifba.academia.programacaosemanal.entity.DiaProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.entity.DiaSemana;
import br.com.ifba.academia.programacaosemanal.entity.ProgramacaoSemanal;
import br.com.ifba.academia.programacaosemanal.repository.ProgramacaoSemanalRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgramacaoSemanalService implements ProgramacaoSemanalIService {
    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    private final ProgramacaoSemanalRepository programacaoRepository;
    private final PessoaIService pessoaService;
    private final FichaTreinoIService fichaTreinoService;
    private final ExercicioIService exercicioService;
    private final ObjectMapperUtil objectMapperUtil;

    public ProgramacaoSemanalService(ProgramacaoSemanalRepository programacaoRepository,
            PessoaIService pessoaService, FichaTreinoIService fichaTreinoService,
            ExercicioIService exercicioService, ObjectMapperUtil objectMapperUtil) {
        this.programacaoRepository = programacaoRepository;
        this.pessoaService = pessoaService;
        this.fichaTreinoService = fichaTreinoService;
        this.exercicioService = exercicioService;
        this.objectMapperUtil = objectMapperUtil;
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramacaoSemanalGetResponseDto buscarPorAluno(Long alunoId) {
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        Pessoa pessoa = pessoaService.findById(alunoId);
        if (!(pessoa instanceof Aluno)) {
            throw new BusinessException("A programação semanal só pode ser consultada para um aluno.");
        }
        return construirResposta(alunoId, programacaoRepository.findByAlunoId(alunoId).orElse(null));
    }

    @Override
    @Transactional
    public ProgramacaoSemanalGetResponseDto salvar(Long alunoId, ProgramacaoSemanalPutRequestDto requisicao) {
        if (requisicao == null || requisicao.getDias() == null) {
            throw new BusinessException("Informe os treinos dos sete dias da semana.");
        }
        Pessoa pessoa = pessoaService.findById(alunoId);
        if (!(pessoa instanceof Aluno aluno) || !Boolean.TRUE.equals(pessoa.getAtivo())) {
            throw new BusinessException("A programação semanal deve ser vinculada a um aluno ativo.");
        }

        ProgramacaoSemanal anterior = programacaoRepository.findByAlunoId(alunoId).orElse(null);
        Map<Long, FichaTreino> fichasDaSemana = anterior == null ? Map.of()
                : anterior.getDias().stream()
                        .map(DiaProgramacaoSemanal::getFichaTreino)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(FichaTreino::getId, Function.identity(), (a, b) -> a));
        Set<Long> fichasReaproveitadas = new HashSet<>();
        List<DiaProgramacaoSemanal> dias = construirDias(
                aluno, requisicao.getDias(), fichasDaSemana, fichasReaproveitadas);
        ProgramacaoSemanal programacao = salvar(aluno, dias);
        return construirResposta(alunoId, programacao);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<ProgramacaoSemanal> findByAlunoId(Long alunoId) {
        return programacaoRepository.findByAlunoId(alunoId);
    }

    @Override
    @Transactional
    public ProgramacaoSemanal salvar(Aluno aluno, List<DiaProgramacaoSemanal> dias) {
        if (aluno == null || aluno.getId() == null) {
            throw new BusinessException("Informe um aluno válido para montar a semana.");
        }
        if (dias == null || dias.size() != DiaSemana.values().length) {
            throw new BusinessException("Informe uma opção para cada dia da semana.");
        }
        Set<DiaSemana> diasInformados = dias.stream()
                .map(DiaProgramacaoSemanal::getDiaSemana)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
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

    private List<DiaProgramacaoSemanal> construirDias(Aluno aluno,
            List<DiaProgramacaoSemanalRequestDto> requisicoes, Map<Long, FichaTreino> fichasDaSemana,
            Set<Long> fichasReaproveitadas) {
        if (requisicoes.size() != DiaSemana.values().length) {
            throw new BusinessException("Informe uma opção para cada dia da semana.");
        }
        List<DiaProgramacaoSemanal> dias = new ArrayList<>();
        for (DiaProgramacaoSemanalRequestDto requisicao : requisicoes) {
            if (requisicao == null || requisicao.getDiaSemana() == null) {
                throw new BusinessException("Informe o dia da semana para cada opção.");
            }
            FichaTreino ficha = requisicao.getTreino() == null ? null
                    : salvarFichaDoDia(aluno, requisicao.getTreino(), fichasDaSemana, fichasReaproveitadas);
            DiaProgramacaoSemanal dia = new DiaProgramacaoSemanal();
            dia.setDiaSemana(requisicao.getDiaSemana());
            dia.setFichaTreino(ficha);
            dias.add(dia);
        }
        return dias;
    }

    private FichaTreino salvarFichaDoDia(Aluno aluno, TreinoProgramacaoSemanalRequestDto requisicao,
            Map<Long, FichaTreino> fichasDaSemana, Set<Long> fichasReaproveitadas) {
        if (requisicao.getDescricao() == null || requisicao.getDescricao().isBlank()) {
            throw new BusinessException("A descrição do treino é obrigatória.");
        }
        if (requisicao.getDescricao().trim().length() > 200) {
            throw new BusinessException("A descrição do treino deve ter no máximo 200 caracteres.");
        }
        FichaTreino fichaExistente = null;
        Long fichaId = requisicao.getFichaTreinoId();
        if (fichaId != null) {
            fichaExistente = fichasDaSemana.get(fichaId);
            if (fichaExistente == null) fichaExistente = fichaTreinoService.findById(fichaId);
            if (fichaExistente.getAluno() == null
                    || !Objects.equals(fichaExistente.getAluno().getId(), aluno.getId())) {
                throw new BusinessException("A ficha de treino informada pertence a outro aluno.");
            }
            if (!Boolean.TRUE.equals(fichaExistente.getAtivo())) fichaExistente = null;
        }
        boolean atualizar = fichaExistente != null && fichasReaproveitadas.add(fichaId);
        FichaTreino ficha = new FichaTreino();
        if (atualizar) {
            ficha.setId(fichaExistente.getId());
        } else {
            ficha.setAluno(aluno);
            ficha.setDataCriacao(LocalDate.now());
        }
        ficha.setDescricao(requisicao.getDescricao().trim());
        List<ItemFicha> itens = construirItens(requisicao.getItens(), atualizar ? fichaExistente : null);
        ficha.setItens(itens);
        itens.forEach(item -> item.setFichaTreino(ficha));
        return atualizar ? fichaTreinoService.update(ficha) : fichaTreinoService.save(ficha);
    }

    private List<ItemFicha> construirItens(List<ItemFichaRequestDto> requisicoes, FichaTreino fichaExistente) {
        List<ItemFicha> itens = new ArrayList<>();
        if (requisicoes == null) return itens;
        for (ItemFichaRequestDto requisicao : requisicoes) {
            if (requisicao == null || requisicao.getExercicioId() == null) {
                throw new BusinessException("Cada item da ficha deve informar um exercício.");
            }
            ItemFicha item = objectMapperUtil.map(requisicao, ItemFicha.class);
            Exercicio exercicio;
            try {
                exercicio = exercicioService.findById(requisicao.getExercicioId());
            } catch (ResourceNotFoundException falha) {
                ItemFicha origemHistorica = buscarItemHistorico(fichaExistente, requisicao.getExercicioId());
                if (origemHistorica == null) {
                    throw new ConflictException("Não é possível adicionar ao treino um exercício removido do catálogo.");
                }
                item.copiarSnapshotHistoricoDe(origemHistorica);
                itens.add(item);
                continue;
            }

            if (Boolean.TRUE.equals(exercicio.getAtivo())) {
                item.setExercicio(exercicio);
            } else {
                ItemFicha origemHistorica = buscarItemHistorico(fichaExistente, requisicao.getExercicioId());
                if (origemHistorica == null) {
                    throw new ConflictException("Não é possível adicionar ao treino um exercício inativo.");
                }
                item.copiarSnapshotHistoricoDe(origemHistorica);
            }
            itens.add(item);
        }
        return itens;
    }

    private ItemFicha buscarItemHistorico(FichaTreino ficha, Long exercicioId) {
        if (ficha == null || ficha.getItens() == null) {
            return null;
        }
        return ficha.getItens().stream()
                .filter(item -> Objects.equals(item.getExercicioIdHistorico(), exercicioId))
                .findFirst()
                .orElse(null);
    }

    private ProgramacaoSemanalGetResponseDto construirResposta(Long alunoId, ProgramacaoSemanal programacao) {
        ProgramacaoSemanalGetResponseDto resposta = new ProgramacaoSemanalGetResponseDto();
        resposta.setAlunoId(alunoId);
        resposta.setConfigurada(programacao != null);
        Map<DiaSemana, DiaProgramacaoSemanal> diasSalvos = programacao == null ? Map.of()
                : programacao.getDias().stream().collect(Collectors.toMap(
                        DiaProgramacaoSemanal::getDiaSemana, Function.identity()));
        List<DiaProgramacaoSemanalGetResponseDto> dias = new ArrayList<>();
        for (DiaSemana diaSemana : DiaSemana.values()) {
            DiaProgramacaoSemanalGetResponseDto diaResposta = new DiaProgramacaoSemanalGetResponseDto();
            diaResposta.setDiaSemana(diaSemana);
            DiaProgramacaoSemanal dia = diasSalvos.get(diaSemana);
            if (dia != null && dia.getFichaTreino() != null) {
                FichaTreino treino = dia.getFichaTreino();
                diaResposta.setFichaTreinoId(treino.getId());
                diaResposta.setTreino(objectMapperUtil.map(treino, FichaTreinoGetResponseDto.class));
            }
            dias.add(diaResposta);
        }
        resposta.setDias(dias);
        return resposta;
    }
}
