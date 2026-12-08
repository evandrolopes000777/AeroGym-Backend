package br.com.ifba.academia.pagamento.service;

import br.com.ifba.academia.pagamento.entity.Pagamento;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PagamentoIService {
    
    Pagamento findById(Long id);
    
    List<Pagamento> findAll();

    Page<Pagamento> findAll(Pageable pageable);

    List<Pagamento> findAllIncluindoInativos();

    Page<Pagamento> findAllIncluindoInativos(Pageable pageable);
    
    List<Pagamento> findByAlunoId(Long alunoId);

    List<Pagamento> findByAlunoIdIncluindoInativos(Long alunoId);
    
    void delete(Long id);
    
    Pagamento save(Pagamento pagamento);
    
    Pagamento update(Pagamento pagamento);
   
}
