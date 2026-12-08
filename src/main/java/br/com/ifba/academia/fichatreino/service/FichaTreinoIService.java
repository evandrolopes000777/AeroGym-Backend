package br.com.ifba.academia.fichatreino.service;

import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FichaTreinoIService {
    
    FichaTreino findById(Long id);
    
    List<FichaTreino> findAll();

    Page<FichaTreino> findAll(Pageable pageable);
    
    List<FichaTreino> findByAlunoId(Long alunoId);
    
    FichaTreino buscarFichaAtual(Long alunoId);
    
    void delete(Long id);
    
    FichaTreino save(FichaTreino ficha);
    
    FichaTreino update(FichaTreino ficha);
    
}
