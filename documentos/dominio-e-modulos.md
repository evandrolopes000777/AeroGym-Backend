# Domínio e módulos

## Entidades principais

| Entidade | Dados e relações observados | Finalidade |
|---|---|---|
| `Pessoa` | Nome, CPF, telefone, nascimento, ativo e indicador de administrador | Identidade civil associada a um usuário e às operações de academia |
| `Usuario` | Login, senha, perfil, ativo e relação um para um com `Pessoa` | Credenciais para autenticação; os perfis aceitos pelo serviço são `ADMIN` e `ALUNO` |
| `Plano` | Nome, duração em dias, valor e ativo | Catálogo de planos da academia |
| `PlanoAluno` | Aluno, plano, início, vencimento e ativo | Vínculo de plano de um aluno; a data de vencimento é calculada a partir da duração |
| `Pagamento` | Aluno, plano opcional, valor, data, forma e ativo | Registro financeiro, com cancelamento lógico pelo campo ativo |
| `Exercicio` | Nome, grupo muscular e ativo | Catálogo de exercícios |
| `FichaTreino` | Descrição, data, aluno, ativo e itens | Treino associado a um aluno |
| `ItemFicha` | Ficha, exercício, séries, repetições e carga | Exercício incluído em uma ficha |

As entidades herdam o ID de `PersistenceEntity`. Os repositórios usam Spring Data JPA; diversas consultas filtram registros ativos.

## Regras de domínio

- Usuários devem ter login, senha, perfil válido e uma pessoa previamente cadastrada. Logins repetidos são recusados.
- Senhas novas são codificadas com BCrypt. No login, credenciais inválidas ou usuário inativo recebem a mesma mensagem para não revelar qual dado falhou. Senhas antigas sem hash são atualizadas para BCrypt após autenticação bem-sucedida.
- A remoção de usuários, pessoas, planos, pagamentos, exercícios e fichas é, em geral, lógica: o registro é marcado como inativo em vez de apagado fisicamente.
- Um aluno não pode receber outro vínculo de plano ativo enquanto já possuir um ativo. O vencimento é calculado com a duração do plano.
- Um pagamento deve ter valor positivo e forma de pagamento. A data pode ser preenchida com a data atual.
- Uma ficha exige aluno e descrição. Itens da ficha se relacionam a exercícios.
- O acesso é liberado quando há plano ativo não vencido e pagamento registrado no período do plano; caso contrário, o serviço retorna uma mensagem de acesso negado.

## Divisão por módulo

- **`pessoa`:** cadastro, pesquisa, atualização e desativação de pessoas.
- **`usuario`:** cadastro, autenticação, perfil, sessão e telas de alunos/administradores.
- **`plano`:** catálogo de planos.
- **`planoaluno`:** contratação/vínculo entre aluno e plano.
- **`pagamento`:** registro, atualização e estorno lógico de pagamentos.
- **`exercicio`:** catálogo de exercícios.
- **`fichatreino`:** fichas de treino e itens associados.
- **`controleacesso`:** decisão de liberação com base em plano e pagamentos.

## DTOs por entidade

Cada entidade JPA tem DTOs próprios de entrada e saída. Os DTOs de criação não recebem o ID gerado pelo banco; os vínculos com outras entidades são representados por IDs nos requests e por resumos nos responses.

O CPF é aceito nos requests de pessoa, mas não aparece no DTO de resposta. A senha só aparece nos requests necessários para cadastro, atualização ou autenticação; nunca faz parte dos DTOs de resposta.

| Entidade | Requests | Responses |
|---|---|---|
| `Pessoa` | `PessoaPostRequestDto`, `PessoaPutRequestDto` | `PessoaGetResponseDto`, `PessoaResumoResponseDto` |
| `Usuario` | `UsuarioPostRequestDto`, `UsuarioPutRequestDto`, `UsuarioLoginRequestDto` | `UsuarioGetResponseDto`, `UsuarioLoginResponseDto` |
| `Plano` | `PlanoPostRequestDto`, `PlanoPutRequestDto` | `PlanoGetResponseDto`, `PlanoResumoResponseDto` |
| `PlanoAluno` | `PlanoAlunoPostRequestDto`, `PlanoAlunoPutRequestDto` | `PlanoAlunoGetResponseDto` |
| `Pagamento` | `PagamentoPostRequestDto`, `PagamentoPutRequestDto` | `PagamentoGetResponseDto` |
| `Exercicio` | `ExercicioPostRequestDto`, `ExercicioPutRequestDto` | `ExercicioGetResponseDto`, `ExercicioResumoResponseDto` |
| `FichaTreino` | `FichaTreinoPostRequestDto`, `FichaTreinoPutRequestDto` | `FichaTreinoGetResponseDto` |
| `ItemFicha` | `ItemFichaRequestDto` (dentro de uma ficha) | `ItemFichaResponseDto` |

O mapper genérico `ObjectMapperUtil` cobre a conversão das entidades e respostas, inclusive relações aninhadas como aluno/plano em pagamentos e exercícios em fichas. Os controllers REST resolvem IDs de associação para entidades antes da persistência. Os domínios persistidos estão publicados em rotas REST; `ItemFicha` é manipulado como parte de uma ficha, enquanto controle de acesso expõe uma consulta específica.

As regras acima vêm dos services existentes. A cobertura de testes automatizados está concentrada na API de usuários; os demais módulos ainda não têm a mesma cobertura de testes registrada em `src/test`.
