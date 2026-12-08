package br.com.ifba.academia.planoaluno.service;

import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.repository.PlanoAlunoRepository;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class PlanoAlunoService implements PlanoAlunoIService {

    @Autowired
    private PlanoAlunoRepository planoAlunoRepository;

    @Override
    @Transactional
    public PlanoAluno save(PlanoAluno planoAluno) {
        if (planoAluno == null) {
            throw new IllegalArgumentException("Os dados nao podem ser nulos.");
        }
        if (planoAluno.getId() != null) {
            throw new IllegalArgumentException("o ID deve ser nulo.");
        }
        if (planoAluno.getAluno() == null || planoAluno.getAluno().getId() == null) {
            throw new IllegalArgumentException("O aluno e estritamente obrigatorio para realizar o vinculo.");
        }
        if (planoAluno.getPlano() == null || planoAluno.getPlano().getId() == null) {
            throw new IllegalArgumentException("O plano da academia deve ser selecionado para o vinculo.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível matricular uma pessoa inativa.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getPlano().getAtivo())) {
            throw new ConflictException("Não é possível vincular um plano inativo.");
        }

        Optional<PlanoAluno> planoAtivo = planoAlunoRepository.findByAlunoIdAndAtivoTrue(planoAluno.getAluno().getId());
        if (planoAtivo.isPresent()) {
            throw new ConflictException("Este aluno já possui um plano ativo. Aguarde o vencimento ou cancele o atual.");
        }

        if (planoAluno.getDataInicio() == null) {
            planoAluno.setDataInicio(LocalDate.now());
        }

        if (planoAluno.getPlano().getDuracaoDias() == null || planoAluno.getPlano().getDuracaoDias() <= 0) {
            throw new IllegalArgumentException("O plano selecionado possui uma duracao invalida.");
        }

        planoAluno.setDataVencimento(planoAluno.getDataInicio().plusDays(planoAluno.getPlano().getDuracaoDias()));
        planoAluno.setAtivo(true);
        
        return planoAlunoRepository.save(planoAluno);
    }

    @Override
    @Transactional
    public PlanoAluno update(PlanoAluno planoAluno) {
        if (planoAluno == null) {
            throw new IllegalArgumentException("Nenhum dado informado para a atualizacao");
        }
        if (planoAluno.getId() == null) {
            throw new IllegalArgumentException("O ID e obrigatorio para qualquer atualizacao.");
        }
        if (planoAluno.getAluno() == null || planoAluno.getPlano() == null) {
            throw new IllegalArgumentException("Para atualizar, os objetos de Aluno e Plano nao podem ser removidos.");
        }
        PlanoAluno atual = planoAlunoRepository.findById(planoAluno.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Registro de plano não encontrado no banco de dados."));
        if (!Boolean.TRUE.equals(atual.getAtivo())) {
            throw new ConflictException("Não é permitido editar uma matrícula cancelada.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível matricular uma pessoa inativa.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getPlano().getAtivo())) {
            throw new ConflictException("Não é possível vincular um plano inativo.");
        }
        if (planoAlunoRepository.existsByAlunoIdAndAtivoTrueAndIdNot(
                planoAluno.getAluno().getId(), planoAluno.getId())) {
            throw new ConflictException("Este aluno já possui outro plano ativo.");
        }
        if (planoAluno.getDataInicio() == null) {
            throw new IllegalArgumentException("A data de início é obrigatória.");
        }
        Integer duracao = planoAluno.getPlano().getDuracaoDias();
        if (duracao == null || duracao <= 0) {
            throw new IllegalArgumentException("O plano selecionado possui uma duração inválida.");
        }

        atual.setAluno(planoAluno.getAluno());
        atual.setPlano(planoAluno.getPlano());
        atual.setDataInicio(planoAluno.getDataInicio());
        atual.setDataVencimento(planoAluno.getDataInicio().plusDays(duracao));
        return planoAlunoRepository.save(atual);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("O ID nao pode estar nulo para cancelar um plano.");
        }
        
        PlanoAluno planoAlunoDb = planoAlunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vínculo de plano inexistente."));

        if (!planoAlunoDb.getAtivo()) {
            throw new ConflictException("O plano selecionado já está cancelado ou inativo.");
        }

        planoAlunoDb.setAtivo(false);
        planoAlunoRepository.save(planoAlunoDb);
    }

    @Override
    public PlanoAluno findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("informe um ID valido.");
        }
        return planoAlunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum plano foi localizado para este ID."));
    }

    @Override
    public List<PlanoAluno> findAll() {
        return planoAlunoRepository.findByAtivoTrue();
    }

    @Override
    public Page<PlanoAluno> findAll(Pageable pageable) {
        return planoAlunoRepository.findByAtivoTrue(pageable);
    }

    @Override
    public List<PlanoAluno> findByAlunoId(Long alunoId) {
        if (alunoId == null) {
            throw new IllegalArgumentException("O ID do aluno é obrigatório para listar seus planos.");
        }
        return planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(alunoId);
    }
}
