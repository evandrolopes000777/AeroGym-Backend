package br.com.ifba.academia.planoaluno.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.academia.plano.dto.PlanoResumoResponseDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PlanoAlunoGetResponseDto {
    private Long id;
    private PessoaResumoResponseDto aluno;
    private PlanoResumoResponseDto plano;
    private LocalDate dataInicio;
    private LocalDate dataVencimento;
    private BigDecimal valorContratado;
    private Boolean ativo;
}
