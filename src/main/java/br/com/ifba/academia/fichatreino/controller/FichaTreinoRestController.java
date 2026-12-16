package br.com.ifba.academia.fichatreino.controller;

import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.service.ExercicioIService;
import br.com.ifba.academia.fichatreino.dto.FichaTreinoGetResponseDto;
import br.com.ifba.academia.fichatreino.dto.FichaTreinoPostRequestDto;
import br.com.ifba.academia.fichatreino.dto.FichaTreinoPutRequestDto;
import br.com.ifba.academia.fichatreino.dto.ItemFichaRequestDto;
import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.service.FichaTreinoIService;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fichas-treino")
public class FichaTreinoRestController {
    private final FichaTreinoIService fichaTreinoService;
    private final PessoaIService pessoaService;
    private final ExercicioIService exercicioService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public FichaTreinoRestController(FichaTreinoIService fichaTreinoService, PessoaIService pessoaService,
            ExercicioIService exercicioService,
            ObjectMapperUtil objectMapperUtil, SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.fichaTreinoService = fichaTreinoService;
        this.pessoaService = pessoaService;
        this.exercicioService = exercicioService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<FichaTreino> fichas = fichaTreinoService.findAll(pageable);
            return fichas.map(ficha -> objectMapperUtil.map(ficha, FichaTreinoGetResponseDto.class));
        }
        return objectMapperUtil.mapAll(fichaTreinoService.findAll(), FichaTreinoGetResponseDto.class);
    }

    @GetMapping("/aluno/{alunoId}")
    @Transactional(readOnly = true)
    public List<FichaTreinoGetResponseDto> findByAlunoId(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, alunoId);
        return objectMapperUtil.mapAll(fichaTreinoService.findByAlunoId(alunoId), FichaTreinoGetResponseDto.class);
    }

    @GetMapping("/aluno/{alunoId}/atual")
    @Transactional(readOnly = true)
    public FichaTreinoGetResponseDto buscarFichaAtual(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, alunoId);
        return objectMapperUtil.map(fichaTreinoService.buscarFichaAtual(alunoId), FichaTreinoGetResponseDto.class);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public FichaTreinoGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        FichaTreino ficha = fichaTreinoService.findById(id);
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, ficha.getAluno().getId());
        return objectMapperUtil.map(ficha, FichaTreinoGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<FichaTreinoGetResponseDto> save(@Valid @RequestBody FichaTreinoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        FichaTreino ficha = objectMapperUtil.map(requisicao, FichaTreino.class);
        Pessoa pessoa = pessoaService.findById(requisicao.getAlunoId());
        if (!(pessoa instanceof Aluno aluno)) {
            throw new BusinessException("A ficha de treino deve pertencer a uma pessoa do tipo aluno.");
        }
        ficha.setAluno(aluno);
        associarItens(ficha, requisicao.getItens());
        FichaTreino salva = fichaTreinoService.save(ficha);
        return ResponseEntity.created(URI.create("/api/fichas-treino/" + salva.getId()))
                .body(objectMapperUtil.map(salva, FichaTreinoGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public FichaTreinoGetResponseDto update(@PathVariable Long id,
            @Valid @RequestBody FichaTreinoPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        FichaTreino ficha = objectMapperUtil.map(requisicao, FichaTreino.class);
        ficha.setId(id);
        ficha.setItens(construirItens(requisicao.getItens(), true));
        return objectMapperUtil.map(fichaTreinoService.update(ficha), FichaTreinoGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        fichaTreinoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private List<ItemFicha> construirItens(List<ItemFichaRequestDto> requisicoes, boolean permitirHistoricos) {
        List<ItemFicha> itens = new ArrayList<>();
        if (requisicoes == null) {
            return itens;
        }
        for (ItemFichaRequestDto requisicao : requisicoes) {
            exigirRequisicao(requisicao);
            ItemFicha item = objectMapperUtil.map(requisicao, ItemFicha.class);
            try {
                Exercicio exercicio = exercicioService.findById(requisicao.getExercicioId());
                if (Boolean.TRUE.equals(exercicio.getAtivo())) {
                    item.setExercicio(exercicio);
                } else if (permitirHistoricos) {
                    item.definirExercicioHistorico(exercicio.getId(), exercicio.getNome(),
                            exercicio.getGrupoMuscular());
                } else {
                    item.setExercicio(exercicio);
                }
            } catch (ResourceNotFoundException falha) {
                if (!permitirHistoricos) {
                    throw falha;
                }
                item.definirExercicioHistorico(requisicao.getExercicioId(), requisicao.getNomeExercicio(),
                        requisicao.getGrupoMuscularExercicio());
            }
            itens.add(item);
        }
        return itens;
    }

    private void associarItens(FichaTreino ficha, List<ItemFichaRequestDto> requisicoes) {
        ficha.setItens(new ArrayList<>());
        construirItens(requisicoes, false).forEach(ficha::adicionarItem);
    }

    private void exigirRequisicao(Object requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
    }
}
