package br.com.ifba.academia.fichatreino.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Data
public class FichaTreinoPostRequestDto {
    @NotBlank(message = "é obrigatória")
    @Size(max = 255, message = "deve ter no máximo 255 caracteres")
    private String descricao;
    @PastOrPresent(message = "não pode estar no futuro")
    private LocalDate dataCriacao;
    @NotNull(message = "é obrigatório")
    @Positive(message = "deve ser um identificador positivo")
    private Long alunoId;
    private List<@Valid ItemFichaRequestDto> itens;
}
