package br.com.ifba.academia.pessoa.service;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.usuario.repository.UsuarioRepository;
import br.com.ifba.academia.usuario.service.SessaoAutenticacaoService;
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
            validarCpf(pessoa.getCpf());
            if (pessoaRepository.existsByCpfAndIdNot(pessoa.getCpf(), pessoa.getId())) {
                throw new ConflictException("Já existe uma pessoa com este CPF cadastrada no sistema.");
            }
            pessoaAtual.setNome(pessoa.getNome());
            pessoaAtual.setCpf(pessoa.getCpf());
            pessoaAtual.setTelefone(pessoa.getTelefone());
            pessoaAtual.setDataNascimento(pessoa.getDataNascimento());
            if (pessoa.getIsAdministrador() != null) {
                pessoaAtual.setIsAdministrador(pessoa.getIsAdministrador());
            }
            return pessoaRepository.save(pessoaAtual);
        }
        throw new BusinessException("Para atualizar os dados o ID e obrigatorio.");
    }

    private void validarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new BusinessException("O CPF deve conter exatamente 11 dígitos.");
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (id != null) {
            Pessoa pessoaDb = pessoaRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Nenhuma pessoa encontrada"));

            if (Boolean.TRUE.equals(pessoaDb.getAtivo())) {
                pessoaDb.setAtivo(false);
                pessoaRepository.save(pessoaDb);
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
