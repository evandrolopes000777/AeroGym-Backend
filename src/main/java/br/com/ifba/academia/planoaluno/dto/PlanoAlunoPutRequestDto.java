package br.com.ifba.academia.planoaluno.dto;

import java.time.LocalDate;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

@Data
public class PlanoAlunoPutRequestDto {
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long alunoId;
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long planoId;
    @NotNull(message = "é obrigatória")
    @PastOrPresent(message = "não pode estar no futuro")
    private LocalDate dataInicio;
    private LocalDate dataVencimento;
    private Boolean ativo;
}
