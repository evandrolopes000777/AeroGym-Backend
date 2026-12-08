package br.com.ifba.academia.pessoa.repository;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);
    
    List<Pessoa> findByAtivoTrue();

    Page<Pessoa> findByAtivoTrue(Pageable pageable);

    List<Pessoa> findByAtivoTrueAndNomeContainingIgnoreCase(String nome);

    Page<Pessoa> findByAtivoTrueAndNomeContainingIgnoreCase(String nome, Pageable pageable);
    
}
