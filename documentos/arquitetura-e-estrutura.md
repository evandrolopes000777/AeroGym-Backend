# Arquitetura e estrutura de pastas

## Organização geral

O código Java está sob `src/main/java/br/com/ifba/academia`. Os pacotes são separados por módulo de domínio e, dentro de cada módulo, por responsabilidade.

```text
br.com.ifba.academia
├── AcademiaApplication.java
├── infrastructure
│   ├── config       # CORS, WebClient, senha e criação inicial de administrador
│   ├── entity       # classe base das entidades persistidas
│   ├── exception    # exceções HTTP e resposta padronizada de erro
│   ├── mapper       # conversão entre entidades e DTOs
│   └── pagination   # detecção de pedidos paginados
├── usuario
│   ├── controller   # adapters internos e controllers REST
│   ├── dto          # contratos da API de usuário
│   ├── entity       # credenciais e perfil
│   ├── repository   # acesso JPA
│   ├── service      # regras de usuário e sessão
├── pessoa           # DTOs, controllers, entidade, repositório e serviços, incluindo ViaCEP
├── plano            # DTOs, controller, entidade, repositório e serviço
├── planoaluno       # DTOs, controller, entidade, repositório e serviço
├── pagamento        # DTOs, controller, entidade, repositório e serviço
├── exercicio        # DTOs, controller, entidade, repositório e serviço
├── fichatreino      # DTOs, controller, entidades, repositório e serviço
└── controleacesso
```

Os controllers REST publicam os contratos usados pelo frontend web. Os adapters anotados com `@Controller` delegam operações aos serviços e não fazem parte da API HTTP. `controleacesso` contém serviço e controller REST, sem entidade própria.

## Responsabilidades das camadas

- **Entity:** representa dados persistidos e relacionamentos JPA. As entidades herdam `PersistenceEntity`, que fornece o identificador `id`.
- **Repository:** usa interfaces Spring Data JPA para consultas e persistência.
- **Service:** aplica validações e regras de domínio, chamando repositórios.
- **Controller:** encaminha operações entre HTTP e serviços. Controllers REST usam DTOs e validam a sessão; adapters anotados com `@Controller` delegam chamadas internas.
- **DTO:** define os dados aceitos e devolvidos pela API, separado das entidades JPA.
- **Infrastructure:** concentra configurações e recursos transversais como mapper e tratamento global de exceções.

Os DTOs foram separados em `dto` dentro de cada domínio persistido e formam os contratos de entrada e saída usados pelos endpoints REST de cada módulo.

## Caminho de uma requisição REST

```text
Cliente HTTP / frontend web
    → RestController do domínio
    → DTO de entrada
    → ObjectMapperUtil e resolução de relações
    → Service com regras de negócio
    → Repository JPA
    → PostgreSQL
    → DTO de saída
```

Os recursos REST incluem usuários, pessoas, planos, vínculos aluno-plano, pagamentos, exercícios, fichas de treino e consulta de controle de acesso. As rotas e suas regras de autorização estão descritas em [api-rest.md](api-rest.md).

As listagens principais usam `Pageable` e os serviços retornam `Page` para consultas paginadas. Os controllers convertem o conteúdo da página para DTOs com `Page.map`; sem parâmetros de paginação, mantêm as respostas em lista para compatibilidade. A consulta de CEP no módulo `pessoa` usa `WebClient` configurado pela infraestrutura.

Quando uma exceção chega à camada HTTP, `ApiExceptionHandler` converte-a em um `ErrorResponse` com status, mensagem e caminho da requisição.

## Persistência e relacionamento

`PersistenceEntity` é uma classe `@MappedSuperclass` com ID gerado por JPA. `Usuario` tem relação um para um com `Pessoa`. `PlanoAluno` e `Pagamento` referenciam `Pessoa`; ambos se relacionam com `Plano` conforme a necessidade do domínio. `FichaTreino` pertence a um aluno e agrega itens; cada `ItemFicha` referencia um exercício.

## Observação de configuração

O ponto de entrada válido é `br.com.ifba.academia.AcademiaApplication`. O arquivo `nbactions.xml` contém um nome de classe principal antigo (`com.ifba.academia.SistemaAcademiaApplication`); ao executar pela linha de comando, use o Maven Wrapper e a classe definida no projeto.
