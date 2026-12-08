package br.com.ifba.academia.usuario.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CadastroAlunoRequestDto {
    @NotBlank(message = "é obrigatório")
    @Size(max = 150, message = "deve ter no máximo 150 caracteres")
    private String nome;

    @NotBlank(message = "é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "deve conter 11 dígitos")
    private String cpf;

    @Pattern(regexp = "|[0-9()+\\-\\s]{8,20}",
            message = "deve conter de 8 a 20 caracteres numéricos ou de formatação")
    private String telefone;

    @NotNull(message = "é obrigatória")
    @Past(message = "deve estar no passado")
    private LocalDate dataNascimento;

    @NotBlank(message = "é obrigatório")
    @Size(max = 50, message = "deve ter no máximo 50 caracteres")
    private String login;

    @NotBlank(message = "é obrigatória")
    @Size(min = 5, max = 100, message = "deve ter entre 5 e 100 caracteres")
    private String senha;
}
