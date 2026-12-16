package br.com.ifba.academia.controleacesso.service;

import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.repository.PlanoAlunoRepository;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ControleAcessoService implements ControleAcessoIService {

    @Autowired
    private PlanoAlunoRepository planoAlunoRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Override
    public String validarAcesso(Long alunoId) {
        if (alunoId == null) {
            throw new BusinessException("O ID do aluno é obrigatório para verificar a liberação da catraca.");
        }

        Pessoa pessoa = pessoaRepository.findById(alunoId).orElse(null);
        if (!(pessoa instanceof Aluno aluno) || !Boolean.TRUE.equals(aluno.getAtivo())) {
            return "ACESSO NEGADO: Cadastro do aluno inativo ou inexistente.";
        }

        List<PlanoAluno> planosAtivos = planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(alunoId);
        if (planosAtivos.isEmpty()) {
            return "ACESSO NEGADO: O aluno nao possui nenhum plano ativo vinculado na academia.";
        }
        if (planosAtivos.size() > 1) {
            return "ACESSO NEGADO: Foram encontradas matrículas ativas duplicadas; procure um administrador.";
        }

        PlanoAluno planoAluno = planosAtivos.get(0);

        if (LocalDate.now().isBefore(planoAluno.getDataInicio())) {
            return "ACESSO NEGADO: O plano atual do aluno ainda não começou.";
        }

        if (LocalDate.now().isAfter(planoAluno.getDataVencimento())) {
            return "ACESSO NEGADO: O plano atual do aluno encontra-se vencido.";
        }

        List<Pagamento> pagamentos = pagamentoRepository.findByPlanoAlunoIdAndAtivoTrue(planoAluno.getId());

        if (pagamentos.isEmpty()) {
            return "ACESSO NEGADO: Pendencia financeira. Nenhum pagamento registrado para este aluno.";
        }

        BigDecimal totalPagoNoPlano = pagamentos.stream()
                .map(Pagamento::getValor)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (planoAluno.getPlano().getValor() == null
                || totalPagoNoPlano.compareTo(planoAluno.getPlano().getValor()) < 0) {
            return "ACESSO NEGADO: Pendência financeira. O total pago ainda não cobre o valor do plano atual.";
        }

        return "ACESSO LIBERADO";
    }
}
