package br.com.ifba.academia.fichatreino.dto;

import java.util.List;
import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class FichaTreinoPutRequestDto {
    @NotBlank(message = "é obrigatória")
    @Size(max = 255, message = "deve ter no máximo 255 caracteres")
    private String descricao;
    private List<@Valid ItemFichaRequestDto> itens;
}
