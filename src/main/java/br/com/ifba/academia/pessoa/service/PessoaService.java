package br.com.ifba.academia.pessoa.service;

import br.com.ifba.academia.pessoa.entity.Pessoa;
import br.com.ifba.academia.pessoa.repository.PessoaRepository;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class PessoaService implements PessoaIService {

    @Autowired
    private PessoaRepository pessoaRepository;

    @Override
    public List<Pessoa> findAll() {
        return pessoaRepository.findByAtivoTrue();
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
            return pessoaRepository.findByNomeContainingIgnoreCase(nome);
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
            if (pessoaRepository.existsById(pessoa.getId())) {
                return pessoaRepository.save(pessoa);
            }
            throw new ResourceNotFoundException("Pessoa nao encontrada");
        }
        throw new BusinessException("Para atualizar os dados o ID e obrigatorio.");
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
                return;
            }
            throw new BusinessException("Esta pessoa ja consta como inativa no sistema");
        }
        throw new BusinessException("O ID da pessoa nao pode ser nulo");
    }
}
