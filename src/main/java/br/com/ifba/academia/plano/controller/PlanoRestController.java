package br.com.ifba.academia.plano.controller;

import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
import br.com.ifba.academia.plano.dto.PlanoGetResponseDto;
import br.com.ifba.academia.plano.dto.PlanoPostRequestDto;
import br.com.ifba.academia.plano.dto.PlanoPutRequestDto;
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
@RequestMapping("/api/planos")
public class PlanoRestController {
    private final PlanoIService planoService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public PlanoRestController(PlanoIService planoService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.planoService = planoService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestParam(required = false) String nome,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<Plano> planos = nome == null || nome.isBlank()
                    ? planoService.findAll(pageable) : planoService.findByNome(nome, pageable);
            return planos.map(plano -> objectMapperUtil.map(plano, PlanoGetResponseDto.class));
        }
        List<Plano> planos = nome == null || nome.isBlank()
                ? planoService.findAll() : planoService.findByNome(nome);
        return objectMapperUtil.mapAll(planos, PlanoGetResponseDto.class);
    }

    @GetMapping("/{id}")
    public PlanoGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        return objectMapperUtil.map(planoService.findById(id), PlanoGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<PlanoGetResponseDto> save(@Valid @RequestBody PlanoPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Plano salvo = planoService.save(objectMapperUtil.map(requisicao, Plano.class));
        return ResponseEntity.created(URI.create("/api/planos/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, PlanoGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public PlanoGetResponseDto update(@PathVariable Long id, @Valid @RequestBody PlanoPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Plano plano = objectMapperUtil.map(requisicao, Plano.class);
        plano.setId(id);
        return objectMapperUtil.map(planoService.update(plano), PlanoGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        planoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
