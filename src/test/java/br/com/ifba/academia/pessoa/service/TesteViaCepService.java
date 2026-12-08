package br.com.ifba.academia.pessoa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.ifba.academia.infrastructure.exception.BusinessException;
import br.com.ifba.academia.infrastructure.exception.ResourceNotFoundException;
import br.com.ifba.academia.pessoa.dto.EnderecoCepResponseDto;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.reactive.function.client.WebClient;

class TesteViaCepService {
    private HttpServer servidor;
    private ViaCepService viaCepService;
    private final AtomicReference<String> corpoResposta = new AtomicReference<>();
    private final AtomicReference<String> caminhoRequisitado = new AtomicReference<>();
    private final AtomicReference<Integer> statusResposta = new AtomicReference<>();

    @BeforeEach
    void configurarServidorLocal() throws IOException {
        corpoResposta.set("""
                {"cep":"01001-000","logradouro":"Praça da Sé","bairro":"Sé","localidade":"São Paulo","uf":"SP"}
                """);
        statusResposta.set(HttpStatus.OK.value());
        caminhoRequisitado.set(null);
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/ws", requisicao -> responder(requisicao));
        servidor.start();

        String urlBase = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/ws";
        viaCepService = new ViaCepService(WebClient.builder().baseUrl(urlBase).build());
    }

    @AfterEach
    void encerrarServidorLocal() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void consultaCepEConverteRespostaDaApi() {
        EnderecoCepResponseDto endereco = viaCepService.buscarPorCep("01001-000");

        assertEquals("01001-000", endereco.getCep());
        assertEquals("São Paulo", endereco.getLocalidade());
        assertEquals("SP", endereco.getUf());
        assertEquals("/ws/01001000/json/", caminhoRequisitado.get());
    }

    @Test
    void aceitaCepSemHifen() {
        EnderecoCepResponseDto endereco = viaCepService.buscarPorCep("01001000");

        assertEquals("01001-000", endereco.getCep());
        assertEquals("/ws/01001000/json/", caminhoRequisitado.get());
    }

    @Test
    void rejeitaCepComFormatoIncorreto() {
        assertThrows(BusinessException.class, () -> viaCepService.buscarPorCep("1234-567"));
        assertThrows(BusinessException.class, () -> viaCepService.buscarPorCep("abc01001000"));
        assertThrows(BusinessException.class, () -> viaCepService.buscarPorCep("0100-1000"));
        assertNull(caminhoRequisitado.get());
    }

    @Test
    void informaQuandoCepNaoExiste() {
        corpoResposta.set("{\"erro\":true}");

        assertThrows(ResourceNotFoundException.class, () -> viaCepService.buscarPorCep("99999-999"));
    }

    @Test
    void converteFalhaDoServicoExternoEmBadGateway() {
        statusResposta.set(HttpStatus.SERVICE_UNAVAILABLE.value());

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> viaCepService.buscarPorCep("01001000"));

        assertEquals(HttpStatus.BAD_GATEWAY, erro.getStatusCode());
    }

    private void responder(com.sun.net.httpserver.HttpExchange requisicao) throws IOException {
        caminhoRequisitado.set(requisicao.getRequestURI().getPath());
        byte[] corpo = corpoResposta.get().getBytes(StandardCharsets.UTF_8);
        requisicao.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        requisicao.sendResponseHeaders(statusResposta.get(), corpo.length);
        try (var saida = requisicao.getResponseBody()) {
            saida.write(corpo);
        }
    }
}
