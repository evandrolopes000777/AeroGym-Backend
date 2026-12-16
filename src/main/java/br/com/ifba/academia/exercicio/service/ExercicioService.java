package br.com.ifba.academia.exercicio.service;

import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.exercicio.repository.ExercicioRepository;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.fichatreino.repository.ItemFichaRepository;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ExercicioService implements ExercicioIService {

    @Autowired
    private ExercicioRepository exercicioRepository;

    @Autowired
    private ItemFichaRepository itemFichaRepository;

    @Override
    @Transactional
    public Exercicio save(Exercicio exercicio) {
        if (exercicio == null) {
            throw new BusinessException("Os dados do exercício são obrigatórios.");
        }
        if (exercicio.getId() != null) {
            throw new BusinessException("O ID deve ser nulo para novos cadastros.");
        }
        normalizarCampos(exercicio);
        validarNome(exercicio.getNome());

        exercicio.setAtivo(true);
        return exercicioRepository.save(exercicio);
    }

    @Override
    @Transactional
    public Exercicio update(Exercicio exercicio) {
        if (exercicio == null) {
            throw new BusinessException("Os dados do exercício são obrigatórios para atualização.");
        }
        if (exercicio.getId() == null) {
            throw new BusinessException("O ID é necessário para atualizar o exercício.");
        }

        Exercicio exercicioDb = exercicioRepository.findById(exercicio.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Exercício não localizado."));

        if (!exercicioDb.getAtivo()) {
            throw new ConflictException("Não é permitido alterar um exercício inativo.");
        }
        normalizarCampos(exercicio);
        validarNome(exercicio.getNome());
        
        // Atualiza apenas os atributos permitidos do catálogo
        exercicioDb.setNome(exercicio.getNome());
        exercicioDb.setGrupoMuscular(exercicio.getGrupoMuscular());

        return exercicioRepository.save(exercicioDb);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new BusinessException("Informe o ID do exercício que deseja remover.");
        }

        Exercicio exercicioDb = exercicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercício não encontrado."));

        List<ItemFicha> itensHistoricos = itemFichaRepository.buscarTodosPorExercicioId(id);
        itensHistoricos.forEach(ItemFicha::desvincularExercicioPreservandoHistorico);
        itemFichaRepository.saveAll(itensHistoricos);
        itemFichaRepository.flush();
        exercicioRepository.delete(exercicioDb);
        exercicioRepository.flush();
    }

    @Override
    public Exercicio findById(Long id) {
        if (id == null) {
            throw new BusinessException("O ID é obrigatório na busca.");
        }
        return exercicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum exercício encontrado."));
    }

    @Override
    public List<Exercicio> findAll() {
        return exercicioRepository.findByAtivoTrue();
    }

    @Override
    public Page<Exercicio> findAll(Pageable pageable) {
        return exercicioRepository.findByAtivoTrue(pageable);
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("O nome do exercício é obrigatório.");
        }
        if (nome.trim().length() > 100) {
            throw new BusinessException("O nome do exercício deve ter no máximo 100 caracteres.");
        }
    }

    private void normalizarCampos(Exercicio exercicio) {
        exercicio.setNome(exercicio.getNome() == null ? null : exercicio.getNome().trim());
        String grupoMuscular = exercicio.getGrupoMuscular();
        if (grupoMuscular != null) {
            grupoMuscular = grupoMuscular.trim();
            exercicio.setGrupoMuscular(grupoMuscular.isEmpty() ? null : grupoMuscular);
        }
    }
}
