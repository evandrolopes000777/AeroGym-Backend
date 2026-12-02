package br.com.ifba.academia.pagamento.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.academia.plano.dto.PlanoResumoResponseDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PagamentoGetResponseDto {
    private Long id;
    private PessoaResumoResponseDto aluno;
    private PlanoResumoResponseDto plano;
    private BigDecimal valor;
    private LocalDate dataPagamento;
    private String formaPagamento;
    private Boolean ativo;
}
