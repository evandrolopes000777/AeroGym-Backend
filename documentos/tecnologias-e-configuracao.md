# Tecnologias e configuração

## Tecnologias do projeto

| Tecnologia | Uso no projeto |
|---|---|
| Java 17 | Linguagem e versão configurada no Maven |
| Spring Boot 4.0.6 | Inicialização e configuração da aplicação |
| Spring Web MVC | Endpoints REST e integração web |
| Spring Data JPA / Hibernate | Persistência e mapeamento objeto-relacional |
| PostgreSQL | Banco relacional configurado por padrão |
| ModelMapper 3.2.4 | Mapeamento objeto a objeto por `ObjectMapperUtil` |
| Lombok | Getters, setters, construtores e métodos comuns nas entidades/DTOs |
| Spring Security Crypto / BCrypt | Codificação e verificação de senhas |
| Swing e AbsoluteLayout | Interface desktop e layouts NetBeans |
| JUnit e Mockito | Testes unitários e de endpoints com MockMvc |
| Maven Wrapper | Build reproduzível por `mvnw.cmd` no Windows |

O projeto não configura Spring Security Web. A autorização das rotas REST é implementada por sessão própria em memória no serviço `SessaoAutenticacaoService`.

## Variáveis e valores padrão

As configurações ficam em `src/main/resources/application.properties`.

| Variável | Valor padrão | Finalidade |
|---|---|---|
| `PORT` | `8080` | Porta HTTP |
| `DB_URL` | `jdbc:postgresql://localhost:5432/aerogym` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | vazio | Senha do banco |
| `AEROGYM_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Origens CORS permitidas, separadas por vírgula |
| `BOOTSTRAP_ADMIN_LOGIN` | `admin@aerogym.local` | Login inicial do administrador |
| `BOOTSTRAP_ADMIN_PASSWORD` | definido no arquivo de propriedades | Senha inicial do administrador |
| `BOOTSTRAP_ADMIN_CPF` | CPF de desenvolvimento definido no arquivo | CPF usado na criação inicial |

O administrador inicial é criado somente quando os parâmetros de bootstrap não estão vazios e o banco ainda não tem usuários. Configure credenciais próprias em cada ambiente e não publique senhas reais.

O Hibernate está configurado com `ddl-auto=update`. Isso mantém o esquema sincronizado durante a inicialização, mas não substitui migrações versionadas em ambientes de produção.
