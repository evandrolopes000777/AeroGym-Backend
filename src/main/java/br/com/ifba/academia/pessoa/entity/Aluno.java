package br.com.ifba.academia.pessoa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "alunos")
@PrimaryKeyJoinColumn(name = "id")
public class Aluno extends Pessoa {
    public Aluno() {
        setTipoPessoa(TipoPessoa.ALUNO);
    }
}
