package br.com.ifba.academia.planoaluno.service;

import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface PlanoAlunoIService {
    
    PlanoAluno findById(Long id);
    
    List<PlanoAluno> findAll();

    List<PlanoAluno> findAllIncluindoInativos();

    Page<PlanoAluno> findAll(Pageable pageable);

    Page<PlanoAluno> findAllIncluindoInativos(Pageable pageable);

    List<PlanoAluno> findByAlunoId(Long alunoId);
    
    void delete(Long id);
    
    PlanoAluno save(PlanoAluno planoAluno);
    
    PlanoAluno update(PlanoAluno planoAluno);

    PlanoAluno criarCicloRenovado(Long id, LocalDate dataPagamento);
    
}
