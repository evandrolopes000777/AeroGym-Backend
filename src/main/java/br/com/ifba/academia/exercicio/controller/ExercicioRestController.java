package br.com.ifba.academia.exercicio.controller;

import br.com.ifba.academia.exercicio.dto.ExercicioGetResponseDto;
import br.com.ifba.academia.exercicio.dto.ExercicioPostRequestDto;
import br.com.ifba.academia.exercicio.dto.ExercicioPutRequestDto;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.service.ExercicioIService;
import br.com.ifba.academia.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.academia.infrastructure.pagination.PaginacaoUtil;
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
@RequestMapping("/api/exercicios")
public class ExercicioRestController {
    private final ExercicioIService exercicioService;
    private final ObjectMapperUtil objectMapperUtil;
    private final SessaoAutenticacaoService sessaoAutenticacaoService;

    public ExercicioRestController(ExercicioIService exercicioService, ObjectMapperUtil objectMapperUtil,
            SessaoAutenticacaoService sessaoAutenticacaoService) {
        this.exercicioService = exercicioService;
        this.objectMapperUtil = objectMapperUtil;
        this.sessaoAutenticacaoService = sessaoAutenticacaoService;
    }

    @GetMapping
    public Object findAll(Pageable pageable, @RequestParam Map<String, String> parametros,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        if (PaginacaoUtil.foiSolicitada(parametros)) {
            Page<Exercicio> exercicios = exercicioService.findAll(pageable);
            return exercicios.map(exercicio -> objectMapperUtil.map(exercicio, ExercicioGetResponseDto.class));
        }
        return objectMapperUtil.mapAll(exercicioService.findAll(), ExercicioGetResponseDto.class);
    }

    @GetMapping("/{id}")
    public ExercicioGetResponseDto findById(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirSessaoValida(autorizacao);
        return objectMapperUtil.map(exercicioService.findById(id), ExercicioGetResponseDto.class);
    }

    @PostMapping
    public ResponseEntity<ExercicioGetResponseDto> save(@Valid @RequestBody ExercicioPostRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Exercicio salvo = exercicioService.save(objectMapperUtil.map(requisicao, Exercicio.class));
        return ResponseEntity.created(URI.create("/api/exercicios/" + salvo.getId()))
                .body(objectMapperUtil.map(salvo, ExercicioGetResponseDto.class));
    }

    @PutMapping("/{id}")
    public ExercicioGetResponseDto update(@PathVariable Long id,
            @Valid @RequestBody ExercicioPutRequestDto requisicao,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        Exercicio exercicio = objectMapperUtil.map(requisicao, Exercicio.class);
        exercicio.setId(id);
        return objectMapperUtil.map(exercicioService.update(exercicio), ExercicioGetResponseDto.class);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String autorizacao) {
        sessaoAutenticacaoService.exigirAdministrador(autorizacao);
        exercicioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
