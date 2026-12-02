package br.com.ifba.academia.pagamento.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PagamentoPutRequestDto {
    private BigDecimal valor;
    private String formaPagamento;
}
