package br.com.ifba.academia.pessoa.controller;

import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.pessoa.dto.EnderecoCepResponseDto;
import br.com.ifba.academia.pessoa.dto.PessoaGetResponseDto;
import br.com.ifba.academia.pessoa.dto.PessoaPostRequestDto;
import br.com.ifba.academia.pessoa.dto.PessoaPutRequestDto;
import br.com.ifba.academia.pessoa.entity.Administrador;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.pessoa.service.ViaCepService;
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
@RequestMapping("/api/pessoas")
public class PessoaRestController {
    private final PessoaIService pessoaService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;
    private final ViaCepService viaCepService;

    public PessoaRestController(PessoaIService pessoaService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService, ViaCepService viaCepService) {
        this.pessoaService = pessoaService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
        this.viaCepService = viaCepService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestParam(required = false) String nome,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<Pessoa> pessoas = nome == null || nome.isBlank()
                    ? pessoaService.findAll(pageable) : pessoaService.findByNome(nome, pageable);
            return pessoas.map(pessoa -> objectMapperUtil.map(pessoa, PessoaGetResponseDto.class));
        }
        List<Pessoa> pessoas = nome == null || nome.isBlank()
                ? pessoaService.findAll() : pessoaService.findByNome(nome);
        return objectMapperUtil.mapAll(pessoas, PessoaGetResponseDto.class);
    }

    @GetMapping("/cep/{cep}")
    public EnderecoCepResponseDto buscarEnderecoPorCep(@PathVariable String cep,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        return viaCepService.buscarPorCep(cep);
    }

    @GetMapping("/{id}")
    public PessoaGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        return objectMapperUtil.map(pessoaService.findById(id), PessoaGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PessoaGetResponseDto> save(@Valid @RequestBody PessoaPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Class<? extends Pessoa> tipo = requisicao.getTipoPessoa() == br.com.ifba.academia.pessoa.entity.TipoPessoa.ADMINISTRADOR
                ? Administrador.class : Aluno.class;
        Pessoa pessoa = objectMapperUtil.map(requisicao, tipo);
        Pessoa salva = pessoaService.save(pessoa);
        URI localizacao = URI.create("/api/pessoas/" + salva.getId());
        return ResponseEntity.created(localizacao)
                .body(objectMapperUtil.map(salva, PessoaGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public PessoaGetResponseDto update(@PathVariable Long id, @Valid @RequestBody PessoaPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Pessoa pessoa = pessoaService.findById(id);
        pessoa.setNome(requisicao.getNome());
        pessoa.setCpf(requisicao.getCpf());
        pessoa.setTelefone(requisicao.getTelefone());
        pessoa.setDataNascimento(requisicao.getDataNascimento());
        return objectMapperUtil.map(pessoaService.update(pessoa), PessoaGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        if (id.equals(sessaoAutenticacaoService.obterPessoaId(autorizacao))) {
            throw new ConflictException("Não é possível desativar a própria pessoa administradora.");
        }
        pessoaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
