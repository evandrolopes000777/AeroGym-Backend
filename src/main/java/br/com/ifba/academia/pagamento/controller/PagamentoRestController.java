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
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.plano.service.PlanoIService;
import br.com.ifba.academia.usuario.entity.Usuario;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoRestController {
    private final PagamentoIService pagamentoService;
    private final PagamentoComMatriculaService pagamentoComMatriculaService;
    private final PessoaIService pessoaService;
    private final PlanoIService planoService;
    private final UsuarioIService usuarioService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public PagamentoRestController(PagamentoIService pagamentoService,
            PagamentoComMatriculaService pagamentoComMatriculaService, PessoaIService pessoaService,
            PlanoIService planoService, UsuarioIService usuarioService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.pagamentoService = pagamentoService;
        this.pagamentoComMatriculaService = pagamentoComMatriculaService;
        this.pessoaService = pessoaService;
        this.planoService = planoService;
        this.usuarioService = usuarioService;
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
        exigirAcessoAoAluno(autorizacao, alunoId);
        List<Pagamento> pagamentos = incluirInativos
                ? pagamentoService.findByAlunoIdIncluindoInativos(alunoId)
                : pagamentoService.findByAlunoId(alunoId);
        return objectMapperUtil.mapAll(pagamentos, PagamentoGetResponseDto.class);
    }

    @GetMapping("/{id}")
    public PagamentoGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        Pagamento pagamento = pagamentoService.findById(id);
        exigirAcessoAoAluno(autorizacao, pagamento.getAluno().getId());
        return objectMapperUtil.map(pagamento, PagamentoGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PagamentoGetResponseDto> save(@Valid @RequestBody PagamentoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        Pagamento pagamento = objectMapperUtil.map(requisicao, Pagamento.class);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), pagamento);
        Pagamento salvo = pagamentoService.save(pagamento);
        return ResponseEntity.created(URI.create("/api/pagamentos/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, PagamentoGetResponseDto.class));
    }

    @PostMapping("/com-plano")
    public ResponseEntity<PagamentoGetResponseDto> saveComPlano(
            @Valid @RequestBody PagamentoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exigirRequisicao(requisicao);
        if (requisicao.getPlanoId() == null) {
            throw new BusinessException("O plano é obrigatório para registrar este pagamento.");
        }
        Pagamento pagamento = objectMapperUtil.map(requisicao, Pagamento.class);
        associarReferencias(requisicao.getAlunoId(), requisicao.getPlanoId(), pagamento);
        Pagamento salvo = pagamentoComMatriculaService.registrar(pagamento);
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

    private void associarReferencias(Long alunoId, Long planoId, Pagamento pagamento) {
        if (alunoId != null) {
            Pessoa aluno = pessoaService.findById(alunoId);
            pagamento.setAluno(aluno);
        }
        if (planoId != null) {
            Plano plano = planoService.findById(planoId);
            pagamento.setPlano(plano);
        }
    }

    private void exigirRequisicao(Object requisicao) {
        if (requisicao == null) {
            throw new BusinessException("O corpo da requisição é obrigatório.");
        }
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
