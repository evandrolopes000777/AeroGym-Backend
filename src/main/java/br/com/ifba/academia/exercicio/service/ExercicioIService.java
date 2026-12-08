package br.com.ifba.academia.exercicio.service;

import br.com.ifba.academia.exercicio.entity.Exercicio;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExercicioIService {
    
    Exercicio findById(Long id);
    
    List<Exercicio> findAll();

    Page<Exercicio> findAll(Pageable pageable);
    
    void delete(Long id);
    
    Exercicio save(Exercicio exercicio);
    
    Exercicio update(Exercicio exercicio);
    
}
