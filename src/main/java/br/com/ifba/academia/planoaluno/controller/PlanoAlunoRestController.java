package br.com.ifba.academia.planoaluno.controller;

import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.plano.service.PlanoIService;
import br.com.ifba.academia.planoaluno.dto.PlanoAlunoGetResponseDto;
import br.com.ifba.academia.planoaluno.dto.PlanoAlunoPostRequestDto;
import br.com.ifba.academia.planoaluno.dto.PlanoAlunoPutRequestDto;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.service.PlanoAlunoIService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/planos-alunos")
public class PlanoAlunoRestController {
    private final PlanoAlunoIService planoAlunoService;
    private final PessoaIService pessoaService;
    private final PlanoIService planoService;
    private final ObjectMapperUtil objectMapperUtil;

    public PlanoAlunoRestController(PlanoAlunoIService planoAlunoService, PessoaIService pessoaService,
            PlanoIService planoService, ObjectMapperUtil objectMapperUtil) {
        this.planoAlunoService = planoAlunoService;
        this.pessoaService = pessoaService;
        this.planoService = planoService;
        this.objectMapperUtil = objectMapperUtil;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestParam(defaultValue = "false") boolean incluirInativos) {
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<PlanoAluno> planos = incluirInativos
                    ? planoAlunoService.findAllIncluindoInativos(pageable)
                    : planoAlunoService.findAll(pageable);
            return planos.map(this::mapearPlanoAluno);
        }
        List<PlanoAluno> planos = incluirInativos
                ? planoAlunoService.findAllIncluindoInativos()
                : planoAlunoService.findAll();
        return planos.stream().map(this::mapearPlanoAluno).toList();
    }

    @GetMapping("/aluno/{alunoId}")
    public List<PlanoAlunoGetResponseDto> findByAlunoId(@PathVariable Long alunoId) {
        return planoAlunoService.findByAlunoId(alunoId).stream().map(this::mapearPlanoAluno).toList();
    }

    @GetMapping("/{id}")
    public PlanoAlunoGetResponseDto findById(@PathVariable Long id) {
        PlanoAluno planoAluno = planoAlunoService.findById(id);
        return mapearPlanoAluno(planoAluno);
    }

    @PostMapping
    public ResponseEntity<PlanoAlunoGetResponseDto> save(@Valid @RequestBody PlanoAlunoPostRequestDto requisicao) {
        exigirRequisicao(requisicao);
        PlanoAluno planoAluno = objectMapperUtil.map(requisicao, PlanoAluno.class);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), planoAluno);
        PlanoAluno salvo = planoAlunoService.save(planoAluno);
        return ResponseEntity.created(URI.create("/api/planos-alunos/" + salvo.getId()))
                .body(mapearPlanoAluno(salvo));
    }

    @PutMapping("/{id}")
    public PlanoAlunoGetResponseDto update(@PathVariable Long id,
            @Valid @RequestBody PlanoAlunoPutRequestDto requisicao) {
        exigirRequisicao(requisicao);
        PlanoAluno planoAluno = objectMapperUtil.map(requisicao, PlanoAluno.class);
        planoAluno.setId(id);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), planoAluno);
        return mapearPlanoAluno(planoAlunoService.update(planoAluno));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        planoAlunoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void associarReferencias(Long alunoId, Long planoId, PlanoAluno planoAluno) {
        if (alunoId != null) {
            Pessoa pessoa = pessoaService.findById(alunoId);
            if (!(pessoa instanceof Aluno aluno)) {
                throw new BusinessException("A matrícula deve pertencer a uma pessoa do tipo aluno.");
            }
            planoAluno.setAluno(aluno);
        }
        if (planoId != null) {
            Plano plano = planoService.findById(planoId);
            planoAluno.setPlano(plano);
        }
    }

    private void exigirRequisicao(Object requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
    }

    private PlanoAlunoGetResponseDto mapearPlanoAluno(PlanoAluno matricula) {
        PlanoAlunoGetResponseDto resposta = objectMapperUtil.map(matricula, PlanoAlunoGetResponseDto.class);
        BigDecimal valorContratado = matricula.getValorContratado();
        if (valorContratado == null && matricula.getPlano() != null) {
            valorContratado = matricula.getPlano().getValor();
        }
        resposta.setValorContratado(valorContratado);
        return resposta;
    }

}
