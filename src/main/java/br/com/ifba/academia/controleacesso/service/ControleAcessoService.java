package br.com.ifba.academia.controleacesso.service;

import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.planoaluno.entity.PlanoAluno;
import br.com.ifba.academia.planoaluno.repository.PlanoAlunoRepository;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
            throw new IllegalArgumentException("O ID do aluno e obrigatorio para verificar a liberacao da catraca.");
        }

        Pessoa aluno = pessoaRepository.findById(alunoId).orElse(null);
        if (aluno == null || !Boolean.TRUE.equals(aluno.getAtivo())) {
            return "ACESSO NEGADO: Cadastro do aluno inativo ou inexistente.";
        }

        Optional<PlanoAluno> planoAtivoOpt = planoAlunoRepository.findByAlunoIdAndAtivoTrue(alunoId);

        if (planoAtivoOpt.isEmpty()) {
            return "ACESSO NEGADO: O aluno nao possui nenhum plano ativo vinculado na academia.";
        }

        PlanoAluno planoAluno = planoAtivoOpt.get();

        if (LocalDate.now().isAfter(planoAluno.getDataVencimento())) {
            return "ACESSO NEGADO: O plano atual do aluno encontra-se vencido.";
        }

        List<Pagamento> pagamentos = pagamentoRepository.findByAlunoIdAndAtivoTrue(alunoId);

        if (pagamentos.isEmpty()) {
            return "ACESSO NEGADO: Pendencia financeira. Nenhum pagamento registrado para este aluno.";
        }

        BigDecimal totalPagoNoPlano = pagamentos.stream()
                .filter(pagamento -> pagamento.getDataPagamento() != null
                        && !pagamento.getDataPagamento().isBefore(planoAluno.getDataInicio()))
                .filter(pagamento -> pagamento.getPlano() == null
                        || Objects.equals(pagamento.getPlano().getId(), planoAluno.getPlano().getId()))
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
