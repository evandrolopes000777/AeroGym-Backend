package br.com.ifba.academia.plano.service;

import br.com.ifba.academia.plano.entity.Plano;
import br.com.ifba.academia.plano.repository.PlanoRepository;
import br.com.ifba.academia.infrastructure.exception.ConflictException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.infrastructure.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class PlanoService implements PlanoIService {

    @Autowired
    private PlanoRepository planoRepository;

    @Override
    public Plano findById(Long id) {
        if (id == null) {
            throw new BusinessException("O ID do plano é obrigatório.");
        }
        return planoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("O plano não foi encontrado com o ID fornecido."));
    }

    @Override
    public List<Plano> findAll() {
        return planoRepository.findByAtivoTrue();
    }

    @Override
    public Page<Plano> findAll(Pageable pageable) {
        return planoRepository.findByAtivoTrue(pageable);
    }

    @Override
    public List<Plano> findByNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("O nome do plano é obrigatório.");
        }
        return planoRepository.findByAtivoTrueAndNomeContainingIgnoreCase(nome);
    }

    @Override
    public Page<Plano> findByNome(String nome, Pageable pageable) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("O nome do plano é obrigatório.");
        }
        return planoRepository.findByAtivoTrueAndNomeContainingIgnoreCase(nome, pageable);
    }

    @Override
    @Transactional
    public Plano save(Plano plano) {
        if (plano == null) {
            throw new BusinessException("Os dados do plano são obrigatórios.");
        }
        if (plano.getId() != null) {
            throw new BusinessException("O ID deve ser nulo para cadastrar um plano.");
        }
        validarNomeEDuracao(plano);
        validarValor(plano.getValor());

        plano.setAtivo(true);
        return planoRepository.save(plano);
    }

    @Override
    @Transactional
    public Plano update(Plano plano) {
        if (plano == null || plano.getId() == null) {
            throw new BusinessException("O plano e o ID são obrigatórios para atualização.");
        }
        
        Plano planoAtual = this.findById(plano.getId());
        validarNomeEDuracao(plano);
        validarValor(plano.getValor());

        planoAtual.setNome(plano.getNome());
        planoAtual.setDuracaoDias(plano.getDuracaoDias());
        planoAtual.setValor(plano.getValor());
        return planoRepository.save(planoAtual);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Plano plano = this.findById(id);

        if (Boolean.FALSE.equals(plano.getAtivo())) {
            throw new ConflictException("O plano já está inativo.");
        }

        plano.setAtivo(false);
        planoRepository.save(plano);
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("O valor do plano deve ser maior que zero.");
        }
    }

    private void validarNomeEDuracao(Plano plano) {
        if (plano.getNome() == null || plano.getNome().isBlank()) {
            throw new BusinessException("O nome do plano é obrigatório.");
        }
        if (plano.getDuracaoDias() == null || plano.getDuracaoDias() <= 0) {
            throw new BusinessException("A duração do plano deve ser maior que zero.");
        }
    }
}
