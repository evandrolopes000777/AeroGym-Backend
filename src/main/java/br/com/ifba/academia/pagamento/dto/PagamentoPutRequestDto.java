package br.com.ifba.academia.pagamento.dto;

import br.com.ifba.academia.pagamento.entity.FormaPagamento;
import java.math.BigDecimal;
import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Data
public class PagamentoPutRequestDto {
    @NotNull(message = "é obrigatório")
    @DecimalMin(value = "0.01", message = "deve ser maior que zero")
    private BigDecimal valor;
    @NotNull(message = "é obrigatória")
    private FormaPagamento formaPagamento;
}
