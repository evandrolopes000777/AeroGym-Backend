package br.com.ifba.academia.planoaluno.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.repository.PlanoAlunoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanoAlunoService implements PlanoAlunoIService {
    @Autowired
    private PlanoAlunoRepository planoAlunoRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Override
    @Transactional
    public PlanoAluno save(PlanoAluno planoAluno) {
        if (planoAluno == null) throw new BusinessException("Os dados da matrícula são obrigatórios.");
        if (planoAluno.getId() != null) throw new BusinessException("O ID deve ser nulo para criar uma matrícula.");
        validarReferencias(planoAluno);
        Long alunoId = planoAluno.getAluno().getId();
        if (pessoaRepository.bloquearPorId(alunoId) == null) {
            throw new ResourceNotFoundException("Aluno não encontrado.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível matricular um aluno inativo.");
        }
        if (!Boolean.TRUE.equals(planoAluno.getPlano().getAtivo())) {
            throw new ConflictException("Não é possível vincular um plano inativo.");
        }
        List<PlanoAluno> matriculasDoAluno = planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(alunoId);
        encerrarMatriculasVencidas(matriculasDoAluno, LocalDate.now());
        if (matriculasDoAluno.stream().anyMatch(matricula -> Boolean.TRUE.equals(matricula.getAtivo()))) {
            throw new ConflictException("Este aluno já possui uma matrícula ativa.");
        }

        if (planoAluno.getDataInicio() == null) planoAluno.setDataInicio(LocalDate.now());
        int duracao = obterDuracao(planoAluno);
        planoAluno.setDataVencimento(planoAluno.getDataInicio().plusDays(duracao));
        planoAluno.setValorContratado(planoAluno.getPlano().getValor());
        planoAluno.setAtivo(true);
        return salvarComUnicidadeAtiva(planoAluno);
    }

    @Override
    @Transactional
    public PlanoAluno update(PlanoAluno dadosAtualizados) {
        if (dadosAtualizados == null || dadosAtualizados.getId() == null) {
            throw new BusinessException("O ID é obrigatório para atualizar a matrícula.");
        }
        validarReferencias(dadosAtualizados);
        PlanoAluno atual = planoAlunoRepository.findById(dadosAtualizados.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada."));
        pessoaRepository.bloquearPorId(atual.getAluno().getId());
        encerrarMatriculasVencidas(atual.getAluno().getId(), LocalDate.now());
        if (!Boolean.TRUE.equals(atual.getAtivo())) {
            throw new ConflictException("Não é permitido editar uma matrícula cancelada.");
        }
        if (!java.util.Objects.equals(atual.getAluno().getId(), dadosAtualizados.getAluno().getId())) {
            throw new ConflictException("Uma matrícula não pode ser transferida para outro aluno.");
        }
        if (pagamentoRepository.existsByPlanoAlunoId(atual.getId())
                && !java.util.Objects.equals(atual.getPlano().getId(), dadosAtualizados.getPlano().getId())) {
            throw new ConflictException("Não é possível trocar o plano de uma matrícula que já possui pagamentos.");
        }
        if (planoAlunoRepository.existsByAlunoIdAndAtivoTrueAndIdNot(
                dadosAtualizados.getAluno().getId(), dadosAtualizados.getId())) {
            throw new ConflictException("Este aluno já possui outra matrícula ativa.");
        }
        if (!Boolean.TRUE.equals(dadosAtualizados.getAluno().getAtivo())) {
            throw new ConflictException("Não é possível matricular um aluno inativo.");
        }
        if (!Boolean.TRUE.equals(dadosAtualizados.getPlano().getAtivo())) {
            throw new ConflictException("Não é possível vincular um plano inativo.");
        }
        if (dadosAtualizados.getDataInicio() == null) {
            throw new BusinessException("A data de início é obrigatória.");
        }
        boolean planoAlterado = !java.util.Objects.equals(
                atual.getPlano().getId(), dadosAtualizados.getPlano().getId());
        if (planoAlterado || atual.getValorContratado() == null) {
            atual.setValorContratado(dadosAtualizados.getPlano().getValor());
        }
        atual.setPlano(dadosAtualizados.getPlano());
        atual.setDataInicio(dadosAtualizados.getDataInicio());
        atual.setDataVencimento(dadosAtualizados.getDataInicio().plusDays(obterDuracao(dadosAtualizados)));
        return salvarComUnicidadeAtiva(atual);
    }

    @Override
    @Transactional
    public PlanoAluno criarCicloRenovado(Long id, LocalDate dataPagamento) {
        if (id == null || dataPagamento == null) {
            throw new BusinessException("A matrícula e a data de pagamento são obrigatórias para renovar.");
        }
        PlanoAluno atual = planoAlunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada."));
        pessoaRepository.bloquearPorId(atual.getAluno().getId());
        if (!Boolean.TRUE.equals(atual.getAtivo())) {
            throw new ConflictException("Não é possível renovar uma matrícula inativa.");
        }
        if (!Boolean.TRUE.equals(atual.getAluno().getAtivo())
                || !Boolean.TRUE.equals(atual.getPlano().getAtivo())) {
            throw new ConflictException("Não é possível renovar uma matrícula de aluno ou plano inativo.");
        }

        LocalDate vencimentoAnterior = atual.getDataVencimento();
        LocalDate base = vencimentoAnterior.isAfter(dataPagamento) ? vencimentoAnterior : dataPagamento;
        PlanoAluno novoCiclo = new PlanoAluno();
        novoCiclo.setAluno(atual.getAluno());
        novoCiclo.setPlano(atual.getPlano());
        novoCiclo.setValorContratado(novoCiclo.getPlano().getValor());
        novoCiclo.setDataInicio(dataPagamento);
        novoCiclo.setDataVencimento(base.plusDays(obterDuracao(atual)));
        novoCiclo.setAtivo(true);

        atual.setAtivo(false);
        planoAlunoRepository.saveAndFlush(atual);
        return salvarComUnicidadeAtiva(novoCiclo);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) throw new BusinessException("O ID é obrigatório para cancelar uma matrícula.");
        PlanoAluno matricula = planoAlunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada."));
        if (!Boolean.TRUE.equals(matricula.getAtivo())) {
            throw new ConflictException("Esta matrícula já está cancelada ou inativa.");
        }
        pessoaRepository.bloquearPorId(matricula.getAluno().getId());
        matricula.setAtivo(false);
        planoAlunoRepository.save(matricula);
    }

    @Override
    public PlanoAluno findById(Long id) {
        if (id == null) throw new BusinessException("O ID é obrigatório.");
        PlanoAluno matricula = planoAlunoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada."));
        usuarioAutorizacaoService.exigirAcessoAoAluno(matricula.getAluno().getId());
        return matricula;
    }

    @Override
    @Transactional
    public List<PlanoAluno> findAll() {
        encerrarMatriculasVencidas(LocalDate.now());
        return planoAlunoRepository.findByAtivoTrue();
    }

    @Override
    @Transactional
    public List<PlanoAluno> findAllIncluindoInativos() {
        encerrarMatriculasVencidas(LocalDate.now());
        return planoAlunoRepository.findAll(Sort.by(
                Sort.Order.desc("dataInicio"), Sort.Order.desc("id")));
    }

    @Override
    @Transactional
    public Page<PlanoAluno> findAll(Pageable pageable) {
        encerrarMatriculasVencidas(LocalDate.now());
        return planoAlunoRepository.findByAtivoTrue(pageable);
    }

    @Override
    @Transactional
    public Page<PlanoAluno> findAllIncluindoInativos(Pageable pageable) {
        encerrarMatriculasVencidas(LocalDate.now());
        return planoAlunoRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public List<PlanoAluno> findByAlunoId(Long alunoId) {
        if (alunoId == null) throw new BusinessException("O ID do aluno é obrigatório para listar suas matrículas.");
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        LocalDate hoje = LocalDate.now();
        List<PlanoAluno> matriculas = planoAlunoRepository.findAllByAlunoId(alunoId);
        encerrarMatriculasVencidas(matriculas, hoje);

        List<PlanoAluno> vigentes = matriculas.stream()
                .filter(matricula -> Boolean.TRUE.equals(matricula.getAtivo()))
                .toList();
        if (!vigentes.isEmpty()) return vigentes;

        PlanoAluno ultimaVencida = null;
        for (PlanoAluno matricula : matriculas) {
            if (matricula.getDataVencimento() != null && matricula.getDataVencimento().isBefore(hoje)
                    && (ultimaVencida == null
                            || matricula.getDataVencimento().isAfter(ultimaVencida.getDataVencimento()))) {
                ultimaVencida = matricula;
            }
        }
        return ultimaVencida == null ? List.of() : List.of(ultimaVencida);
    }

    private void encerrarMatriculasVencidas(LocalDate hoje) {
        encerrarMatriculasVencidas(
                planoAlunoRepository.findByAtivoTrueAndDataVencimentoBefore(hoje), hoje);
    }

    private void encerrarMatriculasVencidas(Long alunoId, LocalDate hoje) {
        encerrarMatriculasVencidas(
                planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(alunoId), hoje);
    }

    private void encerrarMatriculasVencidas(List<PlanoAluno> matriculas, LocalDate hoje) {
        List<PlanoAluno> vencidas = matriculas.stream()
                .filter(matricula -> Boolean.TRUE.equals(matricula.getAtivo())
                        && matricula.getDataVencimento() != null
                        && matricula.getDataVencimento().isBefore(hoje))
                .toList();
        vencidas.forEach(matricula -> matricula.setAtivo(false));
        if (!vencidas.isEmpty()) planoAlunoRepository.saveAll(vencidas);
    }

    private void validarReferencias(PlanoAluno matricula) {
        if (matricula.getAluno() == null || matricula.getAluno().getId() == null) {
            throw new BusinessException("O aluno é obrigatório para criar uma matrícula.");
        }
        if (matricula.getPlano() == null || matricula.getPlano().getId() == null) {
            throw new BusinessException("O plano é obrigatório para criar uma matrícula.");
        }
        if (matricula.getPlano().getDuracaoDias() == null || matricula.getPlano().getDuracaoDias() <= 0) {
            throw new BusinessException("O plano selecionado possui duração inválida.");
        }
    }

    private int obterDuracao(PlanoAluno matricula) {
        Integer duracao = matricula.getPlano().getDuracaoDias();
        if (duracao == null || duracao <= 0) {
            throw new BusinessException("O plano selecionado possui duração inválida.");
        }
        return duracao;
    }

    private PlanoAluno salvarComUnicidadeAtiva(PlanoAluno matricula) {
        try {
            return planoAlunoRepository.saveAndFlush(matricula);
        } catch (DataIntegrityViolationException excecao) {
            if (violouUnicidadeDeMatriculaAtiva(excecao)) {
                throw new ConflictException("Este aluno já possui uma matrícula ativa.");
            }
            throw excecao;
        }
    }

    private boolean violouUnicidadeDeMatriculaAtiva(DataIntegrityViolationException excecao) {
        for (Throwable causa = excecao; causa != null; causa = causa.getCause()) {
            if (causa instanceof org.hibernate.exception.ConstraintViolationException violacao) {
                String constraint = violacao.getConstraintName();
                return "uk_planos_alunos_ativo".equalsIgnoreCase(constraint)
                        || "uk_planos_alunos_aluno_ativo".equalsIgnoreCase(constraint);
            }
        }
        return false;
    }
}
