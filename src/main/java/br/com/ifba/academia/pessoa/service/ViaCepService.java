package br.com.ifba.academia.pessoa.service;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.pessoa.dto.EnderecoCepResponseDto;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ViaCepService {
    private final WebClient viaCepWebClient;

    public ViaCepService(WebClient viaCepWebClient) {
        this.viaCepWebClient = viaCepWebClient;
    }

    public EnderecoCepResponseDto buscarPorCep(String cep) {
        String cepInformado = cep == null ? "" : cep.trim();
        if (!cepInformado.matches("\\d{5}-?\\d{3}")) {
            throw new BusinessException("O CEP deve conter 8 dígitos e pode usar um hífen após o quinto dígito.");
        }
        String cepNormalizado = cepInformado.replace("-", "");

        EnderecoCepResponseDto endereco;
        try {
            endereco = viaCepWebClient.get()
                    .uri("/{cep}/json/", cepNormalizado)
                    .retrieve()
                    .bodyToMono(EnderecoCepResponseDto.class)
                    .block(Duration.ofSeconds(5));
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Não foi possível consultar o serviço ViaCEP.");
        }

        if (endereco != null && Boolean.TRUE.equals(endereco.getErro())) {
            throw new ResourceNotFoundException("CEP não encontrado.");
        }
        if (endereco == null || endereco.getCep() == null || endereco.getCep().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "O serviço ViaCEP retornou uma resposta inválida.");
        }
        return endereco;
    }
}
