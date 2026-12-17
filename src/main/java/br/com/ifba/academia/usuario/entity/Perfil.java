package br.com.ifba.academia.usuario.entity;

import br.com.ifba.academia.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "perfis")
@Getter
@Setter
@NoArgsConstructor
public class Perfil extends PersistenceEntity {
    public static final String ADMIN = "ADMIN";
    public static final String ALUNO = "ALUNO";

    @NotBlank
    @Size(max = 20)
    @Column(name = "nome", nullable = false, unique = true, length = 20)
    private String nome;

    public Perfil(String nome) {
        this.nome = nome;
    }
}
