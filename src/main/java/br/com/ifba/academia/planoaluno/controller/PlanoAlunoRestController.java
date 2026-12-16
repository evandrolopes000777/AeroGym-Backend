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
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestHeader;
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
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public PlanoAlunoRestController(PlanoAlunoIService planoAlunoService, PessoaIService pessoaService,
            PlanoIService planoService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.planoAlunoService = planoAlunoService;
        this.pessoaService = pessoaService;
        this.planoService = planoService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestParam(defaultValue = "false") boolean incluirInativos,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<PlanoAluno> planos = incluirInativos
                    ? planoAlunoService.findAllIncluindoInativos(pageable)
                    : planoAlunoService.findAll(pageable);
            return planos.map(plano -> objectMapperUtil.map(plano, PlanoAlunoGetResponseDto.class));
        }
        List<PlanoAluno> planos = incluirInativos
                ? planoAlunoService.findAllIncluindoInativos()
                : planoAlunoService.findAll();
        return objectMapperUtil.mapAll(planos, PlanoAlunoGetResponseDto.class);
    }

    @GetMapping("/aluno/{alunoId}")
    public List<PlanoAlunoGetResponseDto> findByAlunoId(@PathVariable Long alunoId,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, alunoId);
        return objectMapperUtil.mapAll(planoAlunoService.findByAlunoId(alunoId), PlanoAlunoGetResponseDto.class);
    }

    @GetMapping("/{id}")
    public PlanoAlunoGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        PlanoAluno planoAluno = planoAlunoService.findById(id);
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, planoAluno.getAluno().getId());
        return objectMapperUtil.map(planoAluno, PlanoAlunoGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PlanoAlunoGetResponseDto> save(@Valid @RequestBody PlanoAlunoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        PlanoAluno planoAluno = objectMapperUtil.map(requisicao, PlanoAluno.class);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), planoAluno);
        PlanoAluno salvo = planoAlunoService.save(planoAluno);
        return ResponseEntity.created(URI.create("/api/planos-alunos/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, PlanoAlunoGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public PlanoAlunoGetResponseDto update(@PathVariable Long id,
            @Valid @RequestBody PlanoAlunoPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        PlanoAluno planoAluno = objectMapperUtil.map(requisicao, PlanoAluno.class);
        planoAluno.setId(id);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), planoAluno);
        return objectMapperUtil.map(planoAlunoService.update(planoAluno), PlanoAlunoGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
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

}
