package br.com.ifba.academia.pessoa.dto;

import br.com.ifba.academia.pessoa.entity.TipoPessoa;
import java.time.LocalDate;
import lombok.Data;

@Data
public class PessoaGetResponseDto {
    private Long id;
    private String nome;
    private String cpf;
    private String telefone;
    private LocalDate dataNascimento;
    private Boolean ativo;
    private TipoPessoa tipoPessoa;
}
