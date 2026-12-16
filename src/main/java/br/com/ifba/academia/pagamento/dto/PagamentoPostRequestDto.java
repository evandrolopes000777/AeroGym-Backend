package br.com.ifba.academia.pagamento.dto;

import br.com.ifba.academia.pagamento.entity.FormaPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

@Data
public class PagamentoPostRequestDto {
    @Positive(message = "deve ser um identificador positivo")
    private Long alunoId;
    @Positive(message = "deve ser um identificador positivo")
    private Long planoId;
    @Positive(message = "deve ser um identificador positivo")
    private Long planoAlunoId;
    @NotNull(message = "é obrigatório")
    @DecimalMin(value = "0.01", message = "deve ser maior que zero")
    private BigDecimal valor;
    @PastOrPresent(message = "não pode estar no futuro")
    private LocalDate dataPagamento;
    @NotNull(message = "é obrigatória")
    private FormaPagamento formaPagamento;
}
