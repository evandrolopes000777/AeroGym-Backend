package br.com.ifba.academia.pessoa.service;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.pessoa.entity.Aluno;
import br.com.ifba.academia.pessoa.entity.TipoPessoa;
import br.com.ifba.academia.planoaluno.repository.PlanoAlunoRepository;
import br.com.ifba.academia.fichatreino.repository.FichaTreinoRepository;
import br.com.ifba.academia.programacaosemanal.repository.ProgramacaoSemanalRepository;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
import br.com.ifba.academia.infrastructure.security.UsuarioAutorizacaoService;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class PessoaService implements PessoaIService {

    @Autowired
    private PessoaRepository pessoaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private SessaoAutenticacaoService sessaoAutenticacaoService;

    @Autowired
    private UsuarioAutorizacaoService usuarioAutorizacaoService;

    @Autowired
    private PlanoAlunoRepository planoAlunoRepository;

    @Autowired
    private FichaTreinoRepository fichaTreinoRepository;

    @Autowired
    private ProgramacaoSemanalRepository programacaoSemanalRepository;

    @Override
    public List<Pessoa> findAll() {
        return pessoaRepository.findByAtivoTrue();
    }

    @Override
    public Page<Pessoa> findAll(Pageable pageable) {
        return pessoaRepository.findByAtivoTrue(pageable);
    }

    @Override
    public Pessoa findById(Long id) {
        if (id != null) {
            return pessoaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro de pessoa nao encontrado"));
        }
        throw new BusinessException("O ID para busca nao pode ser nulo");
    }

    @Override
    public List<Pessoa> findByNome(String nome) {
        if (nome != null && !nome.isBlank()) {
            return pessoaRepository.findByAtivoTrueAndNomeContainingIgnoreCase(nome);
        }
        throw new BusinessException("O nome para a pesquisa de alunos/funcionarios e obrigatorio");
    }

    @Override
    public Page<Pessoa> findByNome(String nome, Pageable pageable) {
        if (nome != null && !nome.isBlank()) {
            return pessoaRepository.findByAtivoTrueAndNomeContainingIgnoreCase(nome, pageable);
        }
        throw new BusinessException("O nome para a pesquisa de alunos/funcionarios e obrigatorio");
    }

    @Override
    @Transactional
    public Pessoa save(Pessoa pessoa) {
        if (pessoa == null) {
            throw new BusinessException("Os dados da pessoa estao nulos");
        }
        if (pessoa.getId() != null) {
            throw new BusinessException("Para cadastrar uma nova pessoa na academia o ID deve ser nulo");
        }
        if (pessoa instanceof Aluno) {
            pessoa.setTipoPessoa(TipoPessoa.ALUNO);
        } else if (pessoa.getTipoPessoa() != TipoPessoa.ADMINISTRADOR) {
            throw new BusinessException("A pessoa deve ser classificada como aluno ou administrador.");
        }
        normalizarCampos(pessoa);
        validarNome(pessoa.getNome());
        validarCpf(pessoa.getCpf());
        if (pessoaRepository.existsByCpf(pessoa.getCpf())) {
            throw new ConflictException("Já existe uma pessoa com este CPF cadastrada no sistema.");
        }
        
        pessoa.setAtivo(true);
        return pessoaRepository.save(pessoa);
    }

    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa) {
        if (pessoa == null) {
            throw new BusinessException("Os dados da pessoa nao podem ser nulos");
        }
        if (pessoa.getId() != null) {
            Pessoa pessoaAtual = pessoaRepository.findById(pessoa.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada"));
            normalizarCampos(pessoa);
            validarNome(pessoa.getNome());
            validarCpf(pessoa.getCpf());
            if (pessoaRepository.existsByCpfAndIdNot(pessoa.getCpf(), pessoa.getId())) {
                throw new ConflictException("Já existe uma pessoa com este CPF cadastrada no sistema.");
            }
            pessoaAtual.setNome(pessoa.getNome());
            pessoaAtual.setCpf(pessoa.getCpf());
            pessoaAtual.setTelefone(pessoa.getTelefone());
            pessoaAtual.setDataNascimento(pessoa.getDataNascimento());
            return pessoaRepository.save(pessoaAtual);
        }
        throw new BusinessException("Para atualizar os dados o ID e obrigatorio.");
    }

    private void validarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new BusinessException("O CPF deve conter exatamente 11 dígitos.");
        }
    }

    private void normalizarCampos(Pessoa pessoa) {
        pessoa.setNome(pessoa.getNome() == null ? null : pessoa.getNome().trim());
        pessoa.setCpf(pessoa.getCpf() == null ? null : pessoa.getCpf().trim());
        pessoa.setTelefone(normalizarOpcional(pessoa.getTelefone()));
    }

    private String normalizarOpcional(String valor) {
        if (valor == null) return null;
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("O nome da pessoa é obrigatório.");
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id != null) {
            usuarioAutorizacaoService.exigirOutraPessoa(id);
            Pessoa pessoaDb = pessoaRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Nenhuma pessoa encontrada"));

            if (Boolean.TRUE.equals(pessoaDb.getAtivo())) {
                pessoaDb.setAtivo(false);
                pessoaRepository.save(pessoaDb);
                if (pessoaDb instanceof Aluno) {
                    planoAlunoRepository.findAllByAlunoIdAndAtivoTrue(id).forEach(matricula -> {
                        matricula.setAtivo(false);
                        planoAlunoRepository.save(matricula);
                    });
                    java.util.Set<Long> fichasInativadas = new java.util.HashSet<>();
                    fichaTreinoRepository.findByAlunoIdAndAtivoTrue(id).forEach(ficha -> {
                        ficha.setAtivo(false);
                        fichaTreinoRepository.save(ficha);
                        if (ficha.getId() != null) fichasInativadas.add(ficha.getId());
                    });
                    programacaoSemanalRepository.findByAlunoId(id).ifPresent(programacao -> {
                        programacao.getDias().stream()
                                .filter(dia -> dia.getFichaTreino() != null
                                        && fichasInativadas.contains(dia.getFichaTreino().getId()))
                                .forEach(dia -> dia.setFichaTreino(null));
                        programacaoSemanalRepository.save(programacao);
                    });
                }
                usuarioRepository.findByPessoaId(id).ifPresent(usuario -> {
                    usuario.setAtivo(false);
                    usuarioRepository.save(usuario);
                    sessaoAutenticacaoService.revogarTodasDoUsuario(usuario.getId());
                });
                return;
            }
            throw new BusinessException("Esta pessoa ja consta como inativa no sistema");
        }
        throw new BusinessException("O ID da pessoa nao pode ser nulo");
    }
}
