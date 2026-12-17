package br.com.ifba.academia.controleacesso.service;

import br.com.ifba.academia.pagamento.entity.Pagamento;
import br.com.ifba.academia.pagamento.repository.PagamentoRepository;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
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

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Override
    public String validarAcesso(Long alunoId) {
        if (alunoId == null) {
            throw new BusinessException("O ID do aluno é obrigatório para verificar a liberação da catraca.");
        }
        usuarioAutorizacaoService.exigirAcessoAoAluno(alunoId);

        Pessoa pessoa = pessoaRepository.findById(alunoId).orElse(null);
        if (!(pessoa instanceof Aluno aluno) || !Boolean.TRUE.equals(aluno.getAtivo())) {
            return "ACESSO NEGADO: Cadastro do aluno inativo ou inexistente.";
        }

        LocalDate hoje = LocalDate.now();
        List<PlanoAluno> planosAtivos = planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(alunoId);
        List<PlanoAluno> naoVencidos = planosAtivos.stream()
                .filter(matricula -> matricula.getDataVencimento() != null
                        && !matricula.getDataVencimento().isBefore(hoje))
                .toList();

        if (naoVencidos.isEmpty()) {
            boolean possuiMatriculaVencida = planoAlunoRepository.findAllByAlunoId(alunoId).stream()
                    .anyMatch(matricula -> matricula.getDataVencimento() != null
                            && matricula.getDataVencimento().isBefore(hoje));
            if (possuiMatriculaVencida || !planosAtivos.isEmpty()) {
                return "ACESSO NEGADO: O plano atual do aluno encontra-se vencido.";
            }
            return "ACESSO NEGADO: O aluno nao possui nenhum plano ativo vinculado na academia.";
        }
        if (naoVencidos.size() > 1) {
            return "ACESSO NEGADO: Foram encontradas matrículas ativas duplicadas; procure um administrador.";
        }

        PlanoAluno planoAluno = naoVencidos.get(0);

        if (hoje.isBefore(planoAluno.getDataInicio())) {
            return "ACESSO NEGADO: O plano atual do aluno ainda não começou.";
        }

        if (hoje.isAfter(planoAluno.getDataVencimento())) {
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

        BigDecimal valorContratado = planoAluno.getValorContratado() != null
                ? planoAluno.getValorContratado() : planoAluno.getPlano().getValor();
        if (valorContratado == null || totalPagoNoPlano.compareTo(valorContratado) < 0) {
            return "ACESSO NEGADO: Pendência financeira. O total pago ainda não cobre o valor contratado.";
        }

        return "ACESSO LIBERADO";
    }
}
