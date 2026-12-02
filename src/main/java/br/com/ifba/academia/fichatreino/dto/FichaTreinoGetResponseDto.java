package br.com.ifba.academia.fichatreino.dto;

import br.com.ifba.academia.pessoa.dto.PessoaResumoResponseDto;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class FichaTreinoGetResponseDto {
    private Long id;
    private String descricao;
    private LocalDate dataCriacao;
    private Boolean ativo;
    private PessoaResumoResponseDto aluno;
    private List<ItemFichaResponseDto> itens;
}
