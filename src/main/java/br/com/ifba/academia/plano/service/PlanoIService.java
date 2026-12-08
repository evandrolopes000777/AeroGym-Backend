package br.com.ifba.academia.plano.service;

import br.com.ifba.academia.plano.entity.Plano;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PlanoIService {
    
    Plano findById(Long id);

    List<Plano> findAll();

    Page<Plano> findAll(Pageable pageable);

    List<Plano> findByNome(String nome);

    Page<Plano> findByNome(String nome, Pageable pageable);
    
    void delete(Long id);

    Plano save(Plano plano);

    Plano update(Plano plano);

    
}
