package br.com.ifba.academia.pessoa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "administradores")
@PrimaryKeyJoinColumn(name = "id")
@NoArgsConstructor
public class Administrador extends Pessoa {
}
