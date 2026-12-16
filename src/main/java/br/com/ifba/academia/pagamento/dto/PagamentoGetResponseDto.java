package br.com.ifba.academia.pagamento.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.academia.plano.dto.PlanoResumoResponseDto;
import br.com.ifba.academia.planoaluno.dto.PlanoAlunoGetResponseDto;
import br.com.ifba.academia.pagamento.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PagamentoGetResponseDto {
    private Long id;
    private PlanoAlunoGetResponseDto planoAluno;
    private PessoaResumoResponseDto aluno;
    private PlanoResumoResponseDto plano;
    private BigDecimal valor;
    private LocalDate dataPagamento;
    private FormaPagamento formaPagamento;
    private Boolean ativo;
}
