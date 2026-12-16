package br.com.ifba.academia.infrastructure.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.SequenceGenerator;
import org.hibernate.Hibernate;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class PersistenceEntity {
    @Id
    @SequenceGenerator(name = "geradorIdAerogym", sequenceName = "aerogym_id_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "geradorIdAerogym")
    protected Long id;

    @Override
    public final boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || Hibernate.getClass(this) != Hibernate.getClass(objeto)) {
            return false;
        }
        PersistenceEntity outraEntidade = (PersistenceEntity) objeto;
        return id != null && id.equals(outraEntidade.id);
    }

    @Override
    public final int hashCode() {
        return id == null ? System.identityHashCode(this) : id.hashCode();
    }
}
