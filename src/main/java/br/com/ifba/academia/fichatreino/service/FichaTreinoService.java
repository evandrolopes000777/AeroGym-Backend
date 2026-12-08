package br.com.ifba.academia.fichatreino.service;

import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.repository.FichaTreinoRepository;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class FichaTreinoService implements FichaTreinoIService {

    @Autowired
    private FichaTreinoRepository fichaTreinoRepository;

    @Override
    @Transactional
    public FichaTreino save(FichaTreino ficha) {
        if (ficha == null) {
            throw new IllegalArgumentException("Os dados da ficha de treino estao nulos");
        }
        if (ficha.getId() != null) {
            throw new IllegalArgumentException("O ID deve ser nulo");
        }
        if (ficha.getAluno() == null || ficha.getAluno().getId() == null) {
            throw new IllegalArgumentException("O aluno da ficha e obrigatorio");
        }
        if (ficha.getDescricao() == null || ficha.getDescricao().trim().isEmpty()) {
            throw new IllegalArgumentException("descricao do treino e obrigatoria (Ex: Treino A - Hipertrofia)");
        }
        if (ficha.getDataCriacao() == null) {
            ficha.setDataCriacao(LocalDate.now());
        }
        
        ficha.setAtivo(true);
        return fichaTreinoRepository.save(ficha);
    }

    @Override
    @Transactional
    public FichaTreino update(FichaTreino ficha) {
        if (ficha == null) {
            throw new IllegalArgumentException("Nenhum dado informado para a atualizacao da ficha");
        }
        if (ficha.getId() == null) {
            throw new IllegalArgumentException("O ID da ficha e obrigatorio");
        }
        
        FichaTreino fichaDb = fichaTreinoRepository.findById(ficha.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ficha de treino não localizada."));
                
        if (!fichaDb.getAtivo()) {
            throw new ConflictException("Não é possível alterar uma ficha de treino que já foi cancelada.");
        }
        if (ficha.getDescricao() == null || ficha.getDescricao().trim().isEmpty()) {
            throw new IllegalArgumentException("A descricao atualizada nao pode ficar em branco");
        }

        fichaDb.setDescricao(ficha.getDescricao());

        fichaDb.getItens().clear(); 
        
        if (ficha.getItens() != null) {
            for (ItemFicha novoItem : ficha.getItens()) {
                fichaDb.adicionarItem(novoItem);
            }
        }

        return fichaTreinoRepository.save(fichaDb);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID nao pode estar nulo");
        }
        
        FichaTreino fichaDb = fichaTreinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhuma ficha de treino localizada."));
                
        if (!fichaDb.getAtivo()) {
            throw new ConflictException("Esta ficha de treino já está desativada.");
        }
        
        fichaDb.setAtivo(false);
        fichaTreinoRepository.save(fichaDb);
    }

    @Override
    public FichaTreino findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID e obrigatorio");
        }
        return fichaTreinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ficha de treino inexistente."));
    }

    @Override
    public List<FichaTreino> findAll() {
        return fichaTreinoRepository.findByAtivoTrue();
    }

    @Override
    public Page<FichaTreino> findAll(Pageable pageable) {
        return fichaTreinoRepository.findByAtivoTrue(pageable);
    }

    @Override
    public List<FichaTreino> findByAlunoId(Long alunoId) {
        if (alunoId == null) {
            throw new IllegalArgumentException("Informe o ID do aluno para visualizar seus treinos");
        }
        return fichaTreinoRepository.findByAlunoIdAndAtivoTrue(alunoId);
    }

    @Override
    public FichaTreino buscarFichaAtual(Long alunoId) {
        if (alunoId == null) {
            throw new IllegalArgumentException("Informe o ID do aluno para buscar o treino mais recente");
        }
        return fichaTreinoRepository.findTopByAlunoIdAndAtivoTrueOrderByDataCriacaoDesc(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Este aluno não possui ficha de treino ativa."));
    }
}
