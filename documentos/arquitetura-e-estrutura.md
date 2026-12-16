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
│   ├── controller   # controllers REST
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

Os controllers REST publicam os contratos usados pelo frontend web e delegam regras de domínio aos services. `controleacesso` contém serviço e controller REST, sem entidade própria.

## Responsabilidades das camadas

- **Entity:** representa dados persistidos e relacionamentos JPA. As entidades herdam `PersistenceEntity`, que fornece o identificador `id`.
- **Repository:** usa interfaces Spring Data JPA para consultas e persistência.
- **Service:** aplica validações e regras de domínio, chamando repositórios.
- **Controller:** encaminha operações entre HTTP e serviços. Controllers REST usam DTOs e delegam autenticação/autorização à infraestrutura de sessão.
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

`PersistenceEntity` é uma classe `@MappedSuperclass` com IDs gerados pela sequence PostgreSQL `aerogym_id_seq` (incremento 1). `Pessoa` é abstrata e usa herança `JOINED` com `Aluno` e `Administrador`; `Usuario.perfil` deve corresponder ao subtipo associado. `PlanoAluno`, `Pagamento`, `FichaTreino` e `ProgramacaoSemanal` referenciam somente `Aluno`. Cada pagamento pertence a uma `PlanoAluno`; aluno e plano da resposta são derivados desse ciclo. Coleções de fichas e programações são `LAZY`, com `EntityGraph` nas consultas que precisam dos filhos.

O backend está configurado com `spring.jpa.hibernate.ddl-auto=update`, que cria as tabelas em um banco vazio e aplica atualizações compatíveis no schema. O banco desta instalação já usa o modelo atual. A atualização automática do Hibernate não transforma dados de um schema legado incompatível.

## Observação de configuração

O ponto de entrada válido é `br.com.ifba.academia.AcademiaApplication`. O arquivo `nbactions.xml` contém um nome de classe principal antigo (`com.ifba.academia.SistemaAcademiaApplication`); ao executar pela linha de comando, use o Maven Wrapper e a classe definida no projeto.
