package br.com.ifba.academia.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PagamentoPostRequestDto {
    private Long alunoId;
    private Long planoId;
    private BigDecimal valor;
    private LocalDate dataPagamento;
    private String formaPagamento;
}
