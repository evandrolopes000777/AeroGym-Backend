# Tecnologias e configuração

## Tecnologias do projeto

| Tecnologia | Uso no projeto |
|---|---|
| Java 17 | Linguagem e versão configurada no Maven |
| Spring Boot 4.0.6 | Inicialização e configuração da aplicação |
| Spring Web MVC | Endpoints REST e integração web |
| Spring WebFlux `WebClient` | Consumo HTTP reativo do serviço público ViaCEP |
| Spring Data JPA / Hibernate | Persistência e mapeamento objeto-relacional |
| PostgreSQL | Banco relacional configurado por padrão |
| ModelMapper 3.2.4 | Mapeamento objeto a objeto por `ObjectMapperUtil` |
| Lombok | Getters, setters, construtores e métodos comuns nas entidades/DTOs |
| Spring Security Crypto / BCrypt | Codificação e verificação de senhas |
| JUnit e Mockito | Testes unitários e de endpoints com MockMvc |
| Maven Wrapper | Build reproduzível por `mvnw.cmd` no Windows |

O projeto não configura Spring Security Web. A autorização das rotas REST é implementada pelo serviço `SessaoAutenticacaoService`, com tokens aleatórios armazenados como hash no PostgreSQL. Eles expiram após 12 horas por padrão e são revogados no logout ou na alteração/desativação da conta.

## Variáveis e valores padrão

As configurações ficam em `src/main/resources/application.properties`.

| Variável | Valor padrão | Finalidade |
|---|---|---|
| `PORT` | `8080` | Porta HTTP |
| `DB_URL` | `jdbc:postgresql://localhost:5432/aerogym` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | vazio | Senha do banco |
| `AEROGYM_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,https://aero-gym-react.vercel.app` | Origens CORS permitidas, separadas por vírgula |
| `VIACEP_BASE_URL` | `https://viacep.com.br/ws` | URL base do serviço ViaCEP |
| `BOOTSTRAP_ADMIN_EMAIL` | vazio | E-mail inicial do administrador |
| `BOOTSTRAP_ADMIN_PASSWORD` | vazio | Senha inicial do administrador |
| `BOOTSTRAP_ADMIN_CPF` | vazio | CPF da pessoa associada ao administrador inicial |
| `AEROGYM_SESSION_TTL` | `PT12H` | Validade de uma sessão autenticada |

O administrador inicial é criado quando os três parâmetros de bootstrap estão definidos e o banco ainda não tem usuários. Mantenha-os somente no ambiente do backend e use `VITE_TEST_EMAIL` e `VITE_TEST_PASSWORD` para dicas locais de desenvolvimento; essas dicas não são compiladas em produção.

O Hibernate usa ddl-auto=update para criar tabelas em um banco vazio e aplicar atualizações compatíveis ao esquema.
