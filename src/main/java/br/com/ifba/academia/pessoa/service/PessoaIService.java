package br.com.ifba.academia.pessoa.service;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PessoaIService {
    
    Pessoa findById(Long id);

    List<Pessoa> findAll();

    Page<Pessoa> findAll(Pageable pageable);
        
    List<Pessoa> findByNome(String nome);

    Page<Pessoa> findByNome(String nome, Pageable pageable);
    
    void delete(Long id);
    
    Pessoa save(Pessoa pessoa);
    
    Pessoa update(Pessoa pessoa);
    
}
