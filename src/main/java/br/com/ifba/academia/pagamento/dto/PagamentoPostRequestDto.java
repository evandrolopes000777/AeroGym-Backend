package br.com.ifba.academia.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Data
public class PagamentoPostRequestDto {
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long alunoId;
    @Positive(message = "deve ser um identificador positivo")
    private Long planoId;
    @NotNull(message = "é obrigatório")
    @DecimalMin(value = "0.01", message = "deve ser maior que zero")
    private BigDecimal valor;
    @PastOrPresent(message = "não pode estar no futuro")
    private LocalDate dataPagamento;
    @NotBlank(message = "é obrigatória")
    @Size(max = 50, message = "deve ter no máximo 50 caracteres")
    private String formaPagamento;
}
