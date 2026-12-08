package br.com.ifba.academia.pagamento.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.service.PlanoAlunoIService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoComMatriculaService {
    private final PagamentoIService pagamentoService;
    private final PlanoAlunoIService planoAlunoService;

    public PagamentoComMatriculaService(PagamentoIService pagamentoService, PlanoAlunoIService planoAlunoService) {
        this.pagamentoService = pagamentoService;
        this.planoAlunoService = planoAlunoService;
    }

    @Transactional
    public Pagamento registrar(Pagamento pagamento) {
        if (pagamento == null || pagamento.getAluno() == null || pagamento.getPlano() == null) {
            throw new BusinessException("Selecione um aluno e um plano para registrar o pagamento.");
        }

        LocalDate dataInicio = pagamento.getDataPagamento() == null
                ? LocalDate.now() : pagamento.getDataPagamento();
        pagamento.setDataPagamento(dataInicio);

        List<PlanoAluno> matriculasAtivas = planoAlunoService.findByAlunoId(pagamento.getAluno().getId());
        if (matriculasAtivas.size() > 1) {
            throw new ConflictException("O aluno possui mais de uma matrícula ativa.");
        }

        if (matriculasAtivas.isEmpty()) {
            PlanoAluno novaMatricula = new PlanoAluno();
            novaMatricula.setAluno(pagamento.getAluno());
            novaMatricula.setPlano(pagamento.getPlano());
            novaMatricula.setDataInicio(dataInicio);
            planoAlunoService.save(novaMatricula);
        } else {
            PlanoAluno matriculaAtual = matriculasAtivas.get(0);
            boolean mudouPlano = matriculaAtual.getPlano() == null
                    || !Objects.equals(matriculaAtual.getPlano().getId(), pagamento.getPlano().getId());
            boolean matriculaVencida = matriculaAtual.getDataVencimento() == null
                    || dataInicio.isAfter(matriculaAtual.getDataVencimento());

            if (mudouPlano || matriculaVencida) {
                PlanoAluno matriculaAtualizada = new PlanoAluno();
                matriculaAtualizada.setId(matriculaAtual.getId());
                matriculaAtualizada.setAluno(pagamento.getAluno());
                matriculaAtualizada.setPlano(pagamento.getPlano());
                matriculaAtualizada.setDataInicio(dataInicio);
                planoAlunoService.update(matriculaAtualizada);
            }
        }

        return pagamentoService.save(pagamento);
    }
}
