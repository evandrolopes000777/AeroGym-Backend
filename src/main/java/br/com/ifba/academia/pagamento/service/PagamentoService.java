package br.com.ifba.academia.pagamento.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService implements PagamentoIService {
    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Override
    @Transactional
    public Pagamento save(Pagamento pagamento) {
        if (pagamento == null) throw new BusinessException("Os dados do pagamento são obrigatórios.");
        if (pagamento.getId() != null) throw new BusinessException("O ID deve ser nulo para registrar um pagamento.");
        if (pagamento.getPlanoAluno() == null || pagamento.getPlanoAluno().getId() == null) {
            throw new BusinessException("A matrícula é obrigatória para registrar um pagamento.");
        }
        if (!Boolean.TRUE.equals(pagamento.getPlanoAluno().getAtivo())) {
            throw new ConflictException("Não é possível registrar pagamento para uma matrícula inativa.");
        }
        if (!Boolean.TRUE.equals(pagamento.getPlanoAluno().getAluno().getAtivo())) {
            throw new ConflictException("Não é possível registrar pagamento para um aluno inativo.");
        }
        if (!Boolean.TRUE.equals(pagamento.getPlanoAluno().getPlano().getAtivo())) {
            throw new ConflictException("Não é possível registrar pagamento para um plano inativo.");
        }
        validarValor(pagamento.getValor());
        if (pagamento.getFormaPagamento() == null) throw new BusinessException("A forma de pagamento é obrigatória.");
        if (pagamento.getDataPagamento() == null) pagamento.setDataPagamento(LocalDate.now());
        if (pagamento.getDataPagamento().isBefore(pagamento.getPlanoAluno().getDataInicio())
                || pagamento.getDataPagamento().isAfter(pagamento.getPlanoAluno().getDataVencimento())) {
            throw new ConflictException("A data do pagamento deve pertencer ao período da matrícula.");
        }
        pagamento.setAtivo(true);
        return pagamentoRepository.save(pagamento);
    }

    @Override
    @Transactional
    public Pagamento update(Pagamento dadosAtualizados) {
        if (dadosAtualizados == null || dadosAtualizados.getId() == null) {
            throw new BusinessException("O ID é obrigatório para atualizar o pagamento.");
        }
        Pagamento pagamento = pagamentoRepository.findById(dadosAtualizados.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado."));
        if (!Boolean.TRUE.equals(pagamento.getAtivo())) {
            throw new ConflictException("Não é permitido alterar um pagamento estornado.");
        }
        validarValor(dadosAtualizados.getValor());
        if (dadosAtualizados.getFormaPagamento() == null) {
            throw new BusinessException("A forma de pagamento é obrigatória.");
        }
        pagamento.setValor(dadosAtualizados.getValor());
        pagamento.setFormaPagamento(dadosAtualizados.getFormaPagamento());
        return pagamentoRepository.save(pagamento);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id == null) throw new BusinessException("O ID é obrigatório para estornar um pagamento.");
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado."));
        if (!Boolean.TRUE.equals(pagamento.getAtivo())) {
            throw new ConflictException("Este pagamento já está estornado ou inativo.");
        }
        pagamento.setAtivo(false);
        pagamentoRepository.save(pagamento);
    }

    @Override
    public Pagamento findById(Long id) {
        if (id == null) throw new BusinessException("Informe um ID válido para buscar o pagamento.");
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não localizado."));
        usuarioAutorizacaoService.exigirAcessoAoAluno(pagamento.getPlanoAluno().getAluno().getId());
        return pagamento;
    }

    @Override
    public List<Pagamento> findAll() {
        return pagamentoRepository.findByAtivoTrue();
    }

    @Override
    public Page<Pagamento> findAll(Pageable pageable) {
        return pagamentoRepository.findByAtivoTrue(pageable);
    }

    @Override
    public List<Pagamento> findAllIncluindoInativos() {
        return pagamentoRepository.findAll();
    }

    @Override
    public Page<Pagamento> findAllIncluindoInativos(Pageable pageable) {
        return pagamentoRepository.findAll(pageable);
    }

    @Override
    public List<Pagamento> findByAlunoId(Long alunoId) {
        validarAlunoId(alunoId);
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        return pagamentoRepository.findByPlanoAluno_Aluno_IdAndAtivoTrue(alunoId);
    }

    @Override
    public List<Pagamento> findByAlunoIdIncluindoInativos(Long alunoId) {
        validarAlunoId(alunoId);
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);
        return pagamentoRepository.findByPlanoAluno_Aluno_Id(alunoId);
    }

    private void validarAlunoId(Long alunoId) {
        if (alunoId == null) throw new BusinessException("O ID do aluno é obrigatório para listar os pagamentos.");
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("O valor do pagamento deve ser maior que zero.");
        }
    }
}
