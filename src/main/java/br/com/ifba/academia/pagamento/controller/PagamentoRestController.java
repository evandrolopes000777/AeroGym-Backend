package br.com.ifba.academia.pagamento.controller;

import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.pagamento.dto.PagamentoGetResponseDto;
import br.com.ifba.academia.pagamento.dto.PagamentoPostRequestDto;
import br.com.ifba.academia.pagamento.dto.PagamentoPutRequestDto;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.service.PagamentoIService;
import br.com.ifba.academia.pagamento.service.PagamentoComMatriculaService;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.plano.service.PlanoIService;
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
@RequestMapping("/api/pagamentos")
public class PagamentoRestController {
    private final PagamentoIService pagamentoService;
    private final PagamentoComMatriculaService pagamentoComMatriculaService;
    private final PessoaIService pessoaService;
    private final PlanoIService planoService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public PagamentoRestController(PagamentoIService pagamentoService,
            PagamentoComMatriculaService pagamentoComMatriculaService, PessoaIService pessoaService,
            PlanoIService planoService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.pagamentoService = pagamentoService;
        this.pagamentoComMatriculaService = pagamentoComMatriculaService;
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
            Page<Pagamento> pagamentos = incluirInativos
                    ? pagamentoService.findAllIncluindoInativos(pageable) : pagamentoService.findAll(pageable);
            return pagamentos.map(pagamento -> objectMapperUtil.map(pagamento, PagamentoGetResponseDto.class));
        }
        List<Pagamento> pagamentos = incluirInativos
                ? pagamentoService.findAllIncluindoInativos() : pagamentoService.findAll();
        return objectMapperUtil.mapAll(pagamentos, PagamentoGetResponseDto.class);
    }

    @GetMapping("/aluno/{alunoId}")
    public List<PagamentoGetResponseDto> findByAlunoId(@PathVariable Long alunoId,
            @RequestParam(defaultValue = "false") boolean incluirInativos,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, alunoId);
        List<Pagamento> pagamentos = incluirInativos
                ? pagamentoService.findByAlunoIdIncluindoInativos(alunoId)
                : pagamentoService.findByAlunoId(alunoId);
        return objectMapperUtil.mapAll(pagamentos, PagamentoGetResponseDto.class);
    }

    @GetMapping("/{id}")
    public PagamentoGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        Pagamento pagamento = pagamentoService.findById(id);
        sessaoAutenticacaoService.exigirAcessoAoAluno(autorizacao, pagamento.getAluno().getId());
        return objectMapperUtil.map(pagamento, PagamentoGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PagamentoGetResponseDto> save(@Valid @RequestBody PagamentoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        if (requisicao.getPlanoAlunoId() == null) {
            throw new BusinessException("A matrícula é obrigatória para registrar um pagamento.");
        }
        Pagamento pagamento = objectMapperUtil.map(requisicao, Pagamento.class);
        Pagamento salvo = pagamentoComMatriculaService.registrarNaMatricula(pagamento, requisicao.getPlanoAlunoId());
        return ResponseEntity.created(URI.create("/api/pagamentos/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, PagamentoGetResponseDto.class));
    }

    @PostMapping("/com-plano")
    public ResponseEntity<PagamentoGetResponseDto> saveComPlano(
            @Valid @RequestBody PagamentoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        if (requisicao.getAlunoId() == null || requisicao.getPlanoId() == null) {
            throw new BusinessException("O aluno e o plano são obrigatórios para registrar este pagamento.");
        }
        Pagamento pagamento = objectMapperUtil.map(requisicao, Pagamento.class);
        Pessoa pessoa = pessoaService.findById(requisicao.getAlunoId());
        if (!(pessoa instanceof Aluno aluno)) {
            throw new BusinessException("O pagamento deve pertencer a uma pessoa do tipo aluno.");
        }
        Plano plano = planoService.findById(requisicao.getPlanoId());
        Pagamento salvo = pagamentoComMatriculaService.registrar(pagamento, aluno, plano);
        return ResponseEntity.created(URI.create("/api/pagamentos/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, PagamentoGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public PagamentoGetResponseDto update(@PathVariable Long id,
            @Valid @RequestBody PagamentoPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        Pagamento pagamento = objectMapperUtil.map(requisicao, Pagamento.class);
        pagamento.setId(id);
        return objectMapperUtil.map(pagamentoService.update(pagamento), PagamentoGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        pagamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void exigirRequisicao(Object requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
    }

}
