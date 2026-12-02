package br.com.ifba.academia.pessoa.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class PessoaPostRequestDto {
    private String nome;
    private String cpf;
    private String telefone;
    private LocalDate dataNascimento;
    private Boolean isAdministrador;
}
