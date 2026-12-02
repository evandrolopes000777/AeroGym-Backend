package br.com.ifba.academia.planoaluno.service;

import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import java.util.List;

public interface PlanoAlunoIService {
    
    PlanoAluno findById(Long id);
    
    List<PlanoAluno> findAll();

    List<PlanoAluno> findByAlunoId(Long alunoId);
    
    void delete(Long id);
    
    PlanoAluno save(PlanoAluno planoAluno);
    
    PlanoAluno update(PlanoAluno planoAluno);
    
}
