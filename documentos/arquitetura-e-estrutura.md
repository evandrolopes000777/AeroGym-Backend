# Arquitetura e estrutura de pastas

## Organização geral

O código Java está sob `src/main/java/br/com/ifba/academia`. Os pacotes são separados por módulo de domínio e, dentro de cada módulo, por responsabilidade.

```text
br.com.ifba.academia
├── AcademiaApplication.java
├── infrastructure
│   ├── config       # CORS, senha e criação inicial de administrador
│   ├── entity       # classe base das entidades persistidas
│   ├── exception    # exceções HTTP e resposta padronizada de erro
│   └── mapper       # conversão entre entidades e DTOs
├── usuario
│   ├── controller   # controllers desktop e controller REST
│   ├── dto          # contratos da API de usuário
│   ├── entity       # credenciais e perfil
│   ├── repository   # acesso JPA
│   ├── service      # regras de usuário e sessão
│   └── view         # telas Swing
├── pessoa           # DTOs, controller, entidade, repositório e serviço
├── plano            # DTOs, controller, entidade, repositório, serviço e view
├── planoaluno       # DTOs, controller, entidade, repositório, serviço e view
├── pagamento        # DTOs, controller, entidade, repositório, serviço e view
├── exercicio        # DTOs, controller, entidade, repositório, serviço e view
├── fichatreino      # DTOs, controller, entidades, repositório, serviço e view
└── controleacesso
```

Os módulos `pessoa`, `plano`, `planoaluno`, `pagamento`, `exercicio` e `fichatreino` também possuem entidades, serviços e repositórios. Alguns deles têm controllers e telas Swing. `controleacesso` contém serviço e interface de serviço, sem controller, entidade ou tela própria.

## Responsabilidades das camadas

- **Entity:** representa dados persistidos e relacionamentos JPA. As entidades herdam `PersistenceEntity`, que fornece o identificador `id`.
- **Repository:** usa interfaces Spring Data JPA para consultas e persistência.
- **Service:** aplica validações e regras de domínio, chamando repositórios.
- **Controller:** encaminha operações entre interface e serviços. `UsuarioRestController` é o controller HTTP; os demais controllers anotados com `@Controller` atendem a interface desktop.
- **DTO:** define os dados aceitos e devolvidos pela API, separado das entidades JPA.
- **Infrastructure:** concentra configurações e recursos transversais como mapper e tratamento global de exceções.
- **View:** contém telas Swing; arquivos `.form` guardam layouts gerados pelo NetBeans.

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

Os recursos REST incluem usuários, pessoas, planos, vínculos aluno-plano, pagamentos, exercícios, fichas de treino e consulta de controle de acesso. As rotas e suas regras de autorização estão descritas em [api-rest.md](api-rest.md). As telas Swing continuam nos módulos como referência para a futura interface web.

Quando uma exceção chega à camada HTTP, `ApiExceptionHandler` converte-a em um `ErrorResponse` com status, mensagem e caminho da requisição.

## Persistência e relacionamento

`PersistenceEntity` é uma classe `@MappedSuperclass` com ID gerado por JPA. `Usuario` tem relação um para um com `Pessoa`. `PlanoAluno` e `Pagamento` referenciam `Pessoa`; ambos se relacionam com `Plano` conforme a necessidade do domínio. `FichaTreino` pertence a um aluno e agrega itens; cada `ItemFicha` referencia um exercício.

## Observação de configuração

O ponto de entrada válido é `br.com.ifba.academia.AcademiaApplication`. O arquivo `nbactions.xml` contém um nome de classe principal antigo (`com.ifba.academia.SistemaAcademiaApplication`); ao executar pela linha de comando, use o Maven Wrapper e a classe definida no projeto.
