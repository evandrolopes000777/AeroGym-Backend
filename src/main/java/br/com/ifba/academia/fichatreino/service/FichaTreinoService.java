package br.com.ifba.academia.fichatreino.service;

import br.com.ifba.academia.fichatreino.entity.FichaTreino;
import br.com.ifba.academia.fichatreino.entity.ItemFicha;
import br.com.ifba.academia.exercicio.entity.Exercicio;
import br.com.ifba.academia.fichatreino.repository.FichaTreinoRepository;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.programacaosemanal.repository.ProgramacaoSemanalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class FichaTreinoService implements FichaTreinoIService {

    @Autowired
    private FichaTreinoRepository fichaTreinoRepository;

    @Autowired
    private ProgramacaoSemanalRepository programacaoSemanalRepository;

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Override
    @Transactional
    public FichaTreino save(FichaTreino ficha) {
        if (ficha == null) {
            throw new BusinessException("Os dados da ficha de treino são obrigatórios.");
        }
        if (ficha.getId() != null) {
            throw new BusinessException("O ID deve ser nulo para cadastrar uma ficha.");
        }
        if (ficha.getAluno() == null || ficha.getAluno().getId() == null) {
            throw new BusinessException("O aluno da ficha é obrigatório.");
        }
        if (!Boolean.TRUE.equals(ficha.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível criar ficha para um aluno inativo.");
        }
        validarDescricao(ficha.getDescricao());
        validarExerciciosAtivos(ficha.getItens(), null);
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
            throw new BusinessException("Os dados da ficha são obrigatórios para atualização.");
        }
        if (ficha.getId() == null) {
            throw new BusinessException("O ID da ficha é obrigatório.");
        }
        
        FichaTreino fichaDb = fichaTreinoRepository.findById(ficha.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ficha de treino não localizada."));
                
        if (!fichaDb.getAtivo()) {
            throw new ConflictException("Não é possível alterar uma ficha de treino que já foi cancelada.");
        }
        if (!Boolean.TRUE.equals(fichaDb.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível alterar ficha de um aluno inativo.");
        }
        validarDescricao(ficha.getDescricao());
        validarExerciciosAtivos(ficha.getItens(), fichaDb);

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
            throw new BusinessException("O ID da ficha é obrigatório para inativar.");
        }
        
        FichaTreino fichaDb = fichaTreinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhuma ficha de treino localizada."));
                
        if (!fichaDb.getAtivo()) {
            throw new ConflictException("Esta ficha de treino já está desativada.");
        }
        
        fichaDb.setAtivo(false);
        fichaTreinoRepository.save(fichaDb);
        programacaoSemanalRepository.findByAlunoId(fichaDb.getAluno().getId()).ifPresent(programacao -> {
            programacao.getDias().stream()
                    .filter(dia -> dia.getFichaTreino() != null
                            && java.util.Objects.equals(dia.getFichaTreino().getId(), fichaDb.getId()))
                    .forEach(dia -> dia.setFichaTreino(null));
            programacaoSemanalRepository.save(programacao);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public FichaTreino findById(Long id) {
        if (id == null) {
            throw new BusinessException("O ID é obrigatório.");
        }
        FichaTreino ficha = fichaTreinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ficha de treino inexistente."));
        usuarioAutorizacaoService.exigirAcessoAoAluno(ficha.getAluno().getId());
        return ficha;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FichaTreino> findAll() {
        return fichaTreinoRepository.findByAtivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FichaTreino> findAll(Pageable pageable) {
        return fichaTreinoRepository.findByAtivoTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FichaTreino> findByAlunoId(Long alunoId) {
        if (alunoId == null) {
            throw new BusinessException("Informe o ID do aluno para visualizar seus treinos.");
        }
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        return fichaTreinoRepository.findByAlunoIdAndAtivoTrue(alunoId);
    }

    @Override
    @Transactional(readOnly = true)
    public FichaTreino buscarFichaAtual(Long alunoId) {
        if (alunoId == null) {
            throw new BusinessException("Informe o ID do aluno para buscar o treino mais recente.");
        }
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        return fichaTreinoRepository.findTopByAlunoIdAndAtivoTrueOrderByDataCriacaoDesc(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Este aluno não possui ficha de treino ativa."));
    }

    private void validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new BusinessException("A descrição do treino é obrigatória.");
        }
        if (descricao.trim().length() > 200) {
            throw new BusinessException("A descrição do treino deve ter no máximo 200 caracteres.");
        }
    }

    private void validarExerciciosAtivos(List<ItemFicha> itens, FichaTreino fichaExistente) {
        if (itens == null) return;
        for (ItemFicha item : itens) {
            if (item == null) {
                throw new ConflictException("A ficha contém um exercício inválido.");
            }
            Exercicio exercicioAssociado = item.getExercicioAssociado();
            if (exercicioAssociado != null) {
                if (!Boolean.TRUE.equals(exercicioAssociado.getAtivo())) {
                    throw new ConflictException("Não é possível adicionar um exercício inativo ao treino.");
                }
                continue;
            }

            Long exercicioIdHistorico = item.getExercicioIdHistorico();
            ItemFicha itemHistorico = fichaExistente == null ? null : fichaExistente.getItens().stream()
                    .filter(existente -> Objects.equals(existente.getExercicioIdHistorico(), exercicioIdHistorico))
                    .findFirst()
                    .orElse(null);
            if (itemHistorico == null || exercicioIdHistorico == null) {
                throw new ConflictException("Somente exercícios já presentes na ficha podem continuar como histórico.");
            }
            item.copiarSnapshotHistoricoDe(itemHistorico);
        }
    }
}
