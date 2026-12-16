package br.com.ifba.academia.pessoa.dto;

import br.com.ifba.academia.pessoa.entity.TipoPessoa;
import java.time.LocalDate;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
public class PessoaPostRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 150, message = "deve ter no máximo 150 caracteres")
    private String nome;
    @NotBlank(message = "é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "deve conter 11 dígitos")
    private String cpf;
    @Pattern(regexp = "|[0-9()+\\-\\s]{8,15}", message = "deve conter de 8 a 15 caracteres numéricos ou de formatação")
    @Size(max = 15, message = "deve ter no máximo 15 caracteres")
    private String telefone;
    @NotNull(message = "é obrigatória")
    @Past(message = "deve estar no passado")
    private LocalDate dataNascimento;
    @NotNull(message = "é obrigatório")
    private TipoPessoa tipoPessoa;
}
