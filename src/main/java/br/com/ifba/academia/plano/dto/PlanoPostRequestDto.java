package br.com.ifba.academia.plano.dto;

import java.math.BigDecimal;
import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Data
public class PlanoPostRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 100, message = "deve ter no máximo 100 caracteres")
    private String nome;
    @NotNull(message = "é obrigatória")
    @Positive(message = "deve ser maior que zero")
    private Integer duracaoDias;
    @NotNull(message = "é obrigatório")
    @DecimalMin(value = "0.01", message = "deve ser maior que zero")
    private BigDecimal valor;
}
