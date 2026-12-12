package br.com.ifba.academia.programacaosemanal.controller;

import br.com.ifba.academia.fichatreino.dto.FichaTreinoGetResponseDto;
import br.com.ifba.academia.fichatreino.dto.ItemFichaRequestDto;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.service.FichaTreinoIService;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.service.ExercicioIService;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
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
import br.com.ifba.academia.programacaosemanal.service.ProgramacaoSemanalIService;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/programacoes-semanais")
public class ProgramacaoSemanalRestController {

    private final ProgramacaoSemanalIService programacaoService;
    private final PessoaIService pessoaService;
    private final FichaTreinoIService fichaTreinoService;
    private final ExercicioIService exercicioService;
    private final UsuarioIService usuarioService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public ProgramacaoSemanalRestController(ProgramacaoSemanalIService programacaoService,
            PessoaIService pessoaService, FichaTreinoIService fichaTreinoService, ExercicioIService exercicioService,
            UsuarioIService usuarioService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.programacaoService = programacaoService;
        this.pessoaService = pessoaService;
        this.fichaTreinoService = fichaTreinoService;
        this.exercicioService = exercicioService;
        this.usuarioService = usuarioService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto buscarPorAluno(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        exigirAcessoAoAluno(autorizacao, alunoId);
        pessoaService.findById(alunoId);
        ProgramacaoSemanal programacao = programacaoService.findByAlunoId(alunoId).orElse(null);
        return construirResposta(alunoId, programacao);
    }

    @Transactional
    @PutMapping("/aluno/{alunoId}")
    public ProgramacaoSemanalGetResponseDto salvar(@PathVariable Long alunoId,
            @Valid @RequestBody ProgramacaoSemanalPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        if (requisicao == null || requisicao.getDias() == null) {
            throw new BusinessException("Informe os treinos dos sete dias da semana.");
        }

        Pessoa aluno = pessoaService.findById(alunoId);
        if (!Boolean.TRUE.equals(aluno.getAtivo()) || Boolean.TRUE.equals(aluno.getIsAdministrador())) {
            throw new BusinessException("A programação semanal deve ser vinculada a um aluno ativo.");
        }

        ProgramacaoSemanal anterior = programacaoService.findByAlunoId(alunoId).orElse(null);
        Map<Long, FichaTreino> fichasDaSemana = anterior == null ? Map.of()
                : anterior.getDias().stream()
                        .map(DiaProgramacaoSemanal::getFichaTreino)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(FichaTreino::getId, Function.identity(), (existente, duplicada) -> existente));
        Set<Long> fichasReaproveitadas = new HashSet<>();
        List<DiaProgramacaoSemanal> dias = construirDias(aluno, requisicao.getDias(), fichasDaSemana, fichasReaproveitadas);
        ProgramacaoSemanal programacao = programacaoService.salvar(aluno, dias);

        Set<Long> fichasMantidas = dias.stream()
                .map(DiaProgramacaoSemanal::getFichaTreino)
                .filter(Objects::nonNull)
                .map(FichaTreino::getId)
                .collect(Collectors.toSet());
        fichasDaSemana.values().stream()
                .filter(ficha -> !fichasMantidas.contains(ficha.getId()) && Boolean.TRUE.equals(ficha.getAtivo()))
                .map(FichaTreino::getId)
                .distinct()
                .forEach(fichaTreinoService::delete);
        return construirResposta(alunoId, programacao);
    }

    private List<DiaProgramacaoSemanal> construirDias(Pessoa aluno,
            List<DiaProgramacaoSemanalRequestDto> requisicoes, Map<Long, FichaTreino> fichasDaSemana,
            Set<Long> fichasReaproveitadas) {
        if (requisicoes.size() != DiaSemana.values().length) {
            throw new BusinessException("Informe uma opção para cada dia da semana.");
        }

        List<DiaProgramacaoSemanal> dias = new ArrayList<>();
        for (DiaProgramacaoSemanalRequestDto requisicao : requisicoes) {
            FichaTreino treino = requisicao.getTreino() == null ? null
                    : salvarFichaDoDia(aluno, requisicao.getTreino(), fichasDaSemana, fichasReaproveitadas);

            DiaProgramacaoSemanal dia = new DiaProgramacaoSemanal();
            dia.setDiaSemana(requisicao.getDiaSemana());
            dia.setFichaTreino(treino);
            dias.add(dia);
        }
        return dias;
    }

    private FichaTreino salvarFichaDoDia(Pessoa aluno, TreinoProgramacaoSemanalRequestDto requisicao,
            Map<Long, FichaTreino> fichasDaSemana, Set<Long> fichasReaproveitadas) {
        FichaTreino fichaExistente = null;
        Long fichaTreinoId = requisicao.getFichaTreinoId();
        if (fichaTreinoId != null) {
            fichaExistente = fichasDaSemana.get(fichaTreinoId);
            if (fichaExistente == null) {
                fichaExistente = fichaTreinoService.findById(fichaTreinoId);
            }
            if (fichaExistente.getAluno() == null
                    || !Objects.equals(fichaExistente.getAluno().getId(), aluno.getId())) {
                throw new BusinessException("A ficha de treino informada pertence a outro aluno.");
            }
            if (!Boolean.TRUE.equals(fichaExistente.getAtivo())) {
                fichaExistente = null;
            }
        }

        boolean atualizarFicha = fichaExistente != null && fichasReaproveitadas.add(fichaTreinoId);
        FichaTreino ficha = new FichaTreino();
        if (atualizarFicha) {
            ficha.setId(fichaExistente.getId());
        } else {
            ficha.setAluno(aluno);
            ficha.setDataCriacao(LocalDate.now());
        }
        ficha.setDescricao(requisicao.getDescricao().trim());
        List<ItemFicha> itens = construirItens(requisicao.getItens());
        ficha.setItens(itens);
        itens.forEach(item -> item.setFichaTreino(ficha));

        return atualizarFicha ? fichaTreinoService.update(ficha) : fichaTreinoService.save(ficha);
    }

    private List<ItemFicha> construirItens(List<ItemFichaRequestDto> requisicoes) {
        List<ItemFicha> itens = new ArrayList<>();
        for (ItemFichaRequestDto requisicao : requisicoes) {
            Exercicio exercicio = exercicioService.findById(requisicao.getExercicioId());
            if (!Boolean.TRUE.equals(exercicio.getAtivo())) {
                throw new ConflictException("Não é possível adicionar um exercício inativo ao treino.");
            }
            ItemFicha item = objectMapperUtil.map(requisicao, ItemFicha.class);
            item.setExercicio(exercicio);
            itens.add(item);
        }
        return itens;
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
            DiaProgramacaoSemanal diaSalvo = diasSalvos.get(diaSemana);
            if (diaSalvo != null && diaSalvo.getFichaTreino() != null) {
                FichaTreino treino = diaSalvo.getFichaTreino();
                diaResposta.setFichaTreinoId(treino.getId());
                diaResposta.setTreino(objectMapperUtil.map(treino, FichaTreinoGetResponseDto.class));
            }
            dias.add(diaResposta);
        }
        resposta.setDias(dias);
        return resposta;
    }

    private void exigirAcessoAoAluno(String autorizacao, Long alunoId) {
        if (sessaoAutenticacaoService.ehAdministrador(autorizacao)) {
            return;
        }
        Usuario usuario = usuarioService.findById(sessaoAutenticacaoService.obterUsuarioId(autorizacao));
        if (usuario.getPessoa() == null || !Objects.equals(usuario.getPessoa().getId(), alunoId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito aos próprios dados.");
        }
    }
}
