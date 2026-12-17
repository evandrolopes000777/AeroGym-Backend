package br.com.ifba.academia.pessoa.controller;

import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.pessoa.dto.EnderecoCepResponseDto;
import br.com.ifba.academia.pessoa.dto.PessoaGetResponseDto;
import br.com.ifba.academia.pessoa.dto.PessoaPostRequestDto;
import br.com.ifba.academia.pessoa.dto.PessoaPutRequestDto;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.service.PessoaIService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pessoas")
public class PessoaRestController {
    private final PessoaIService pessoaService;
    private final ObjectMapperUtil objectMapperUtil;
    private final ViaCepService viaCepService;

    public PessoaRestController(PessoaIService pessoaService, ObjectMapperUtil objectMapperUtil,
            ViaCepService viaCepService) {
        this.pessoaService = pessoaService;
        this.objectMapperUtil = objectMapperUtil;
        this.viaCepService = viaCepService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestParam(required = false) String nome) {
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
    public EnderecoCepResponseDto buscarEnderecoPorCep(@PathVariable String cep) {
        return viaCepService.buscarPorCep(cep);
    }

    @GetMapping("/{id}")
    public PessoaGetResponseDto findById(@PathVariable Long id) {
        return objectMapperUtil.map(pessoaService.findById(id), PessoaGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PessoaGetResponseDto> save(@Valid @RequestBody PessoaPostRequestDto requisicao) {
        Pessoa pessoa = requisicao.getTipoPessoa() == br.com.ifba.academia.pessoa.entity.TipoPessoa.ADMINISTRADOR
                ? new Pessoa() : new Aluno();
        pessoa.setNome(requisicao.getNome());
        pessoa.setCpf(requisicao.getCpf());
        pessoa.setTelefone(requisicao.getTelefone());
        pessoa.setDataNascimento(requisicao.getDataNascimento());
        pessoa.setTipoPessoa(requisicao.getTipoPessoa());
        Pessoa salva = pessoaService.save(pessoa);
        URI localizacao = URI.create("/api/pessoas/" + salva.getId());
        return ResponseEntity.created(localizacao)
                .body(objectMapperUtil.map(salva, PessoaGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public PessoaGetResponseDto update(@PathVariable Long id, @Valid @RequestBody PessoaPutRequestDto requisicao) {
        Pessoa pessoa = pessoaService.findById(id);
        pessoa.setNome(requisicao.getNome());
        pessoa.setCpf(requisicao.getCpf());
        pessoa.setTelefone(requisicao.getTelefone());
        pessoa.setDataNascimento(requisicao.getDataNascimento());
        return objectMapperUtil.map(pessoaService.update(pessoa), PessoaGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pessoaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
