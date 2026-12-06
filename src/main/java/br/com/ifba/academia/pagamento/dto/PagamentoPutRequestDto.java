package br.com.ifba.academia.pagamento.dto;

import java.math.BigDecimal;
import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class PagamentoPutRequestDto {
    @NotNull(message = "é obrigatório")
    @DecimalMin(value = "0.01", message = "deve ser maior que zero")
    private BigDecimal valor;
    @NotBlank(message = "é obrigatória")
    @Size(max = 50, message = "deve ter no máximo 50 caracteres")
    private String formaPagamento;
}
