package br.com.ifba.academia.pagamento.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.service.PlanoAlunoIService;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoComMatriculaService {
    private final PagamentoIService pagamentoService;
    private final PlanoAlunoIService planoAlunoService;
    private final PagamentoRepository pagamentoRepository;

    public PagamentoComMatriculaService(PagamentoIService pagamentoService, PlanoAlunoIService planoAlunoService,
            PagamentoRepository pagamentoRepository) {
        this.pagamentoService = pagamentoService;
        this.planoAlunoService = planoAlunoService;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public Pagamento registrar(Pagamento pagamento, Aluno aluno, Plano plano) {
        if (pagamento == null || aluno == null || plano == null || aluno.getId() == null || plano.getId() == null) {
            throw new BusinessException("Selecione um aluno e um plano para registrar o pagamento.");
        }
        LocalDate dataPagamento = pagamento.getDataPagamento() == null
                ? LocalDate.now() : pagamento.getDataPagamento();
        pagamento.setDataPagamento(dataPagamento);

        List<PlanoAluno> matriculasAtivas = planoAlunoService.findByAlunoId(aluno.getId()).stream()
                .filter(matricula -> Boolean.TRUE.equals(matricula.getAtivo()))
                .toList();
        if (matriculasAtivas.size() > 1) {
            throw new ConflictException("O aluno possui mais de uma matrícula ativa.");
        }

        PlanoAluno matricula;
        if (matriculasAtivas.isEmpty()) {
            matricula = novaMatricula(aluno, plano, dataPagamento);
        } else {
            PlanoAluno atual = matriculasAtivas.get(0);
            boolean mesmoPlano = atual.getPlano() != null
                    && Objects.equals(atual.getPlano().getId(), plano.getId());
            boolean vigente = atual.getDataVencimento() != null
                    && !dataPagamento.isAfter(atual.getDataVencimento());
            if (mesmoPlano && vigente) {
                BigDecimal totalPagoNoCiclo = pagamentoRepository.findByPlanoAlunoIdAndAtivoTrue(atual.getId())
                        .stream()
                        .map(Pagamento::getValor)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal valorContratado = atual.getValorContratado() != null
                        ? atual.getValorContratado() : atual.getPlano().getValor();
                if (valorContratado != null && totalPagoNoCiclo.compareTo(valorContratado) >= 0) {
                    matricula = planoAlunoService.criarCicloRenovado(atual.getId(), dataPagamento);
                } else {
                    matricula = atual;
                }
            } else {
                planoAlunoService.delete(atual.getId());
                matricula = novaMatricula(aluno, plano, dataPagamento);
            }
        }

        pagamento.setPlanoAluno(matricula);
        return pagamentoService.save(pagamento);
    }

    @Transactional
    public Pagamento registrarNaMatricula(Pagamento pagamento, Long planoAlunoId) {
        if (pagamento == null || planoAlunoId == null) {
            throw new BusinessException("Informe os dados do pagamento e a matrícula.");
        }
        pagamento.setPlanoAluno(planoAlunoService.findById(planoAlunoId));
        return pagamentoService.save(pagamento);
    }

    private PlanoAluno novaMatricula(Aluno aluno, Plano plano, LocalDate dataInicio) {
        PlanoAluno nova = new PlanoAluno();
        nova.setAluno(aluno);
        nova.setPlano(plano);
        nova.setDataInicio(dataInicio);
        return planoAlunoService.save(nova);
    }
}
