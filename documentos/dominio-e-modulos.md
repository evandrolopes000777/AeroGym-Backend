# Domínio e módulos

## Entidades principais

| Entidade | Dados e relações observados | Finalidade |
|---|---|---|
| `Pessoa` | Nome, CPF, telefone, nascimento e ativo; classe abstrata com subtipos `Aluno` e `Administrador` | Identidade civil associada a um usuário e às operações de academia |
| `Usuario` | E-mail, senha, perfil enum, ativo e relação um para um com `Pessoa` | Credenciais; `ADMIN` deve apontar para `Administrador` e `ALUNO` para `Aluno` |
| `Plano` | Nome, duração em dias, valor e ativo | Catálogo de planos da academia |
| `PlanoAluno` | Aluno, plano, início, vencimento e ativo | Vínculo de plano de um aluno; a data de vencimento é calculada a partir da duração |
| `Pagamento` | Matrícula (`PlanoAluno`), valor, data, forma enum e ativo | Registro financeiro ligado a um ciclo; aluno e plano são derivados da matrícula |
| `Exercicio` | Nome, grupo muscular e ativo | Catálogo de exercícios |
| `FichaTreino` | Descrição, data, aluno, ativo e itens | Treino associado a um aluno |
| `ItemFicha` | Ficha, referência opcional ao exercício, snapshot do nome e grupo muscular, séries, repetições e carga | Exercício incluído em uma ficha, mantendo seus dados históricos após remoção do catálogo |

As entidades herdam o ID de `PersistenceEntity`. Os repositórios usam Spring Data JPA; diversas consultas filtram registros ativos.

## Regras de domínio

- Usuários devem ter e-mail válido e único, senha, perfil válido e uma pessoa previamente cadastrada. E-mails são normalizados para minúsculas antes da validação de unicidade e persistência.
- Pessoas inativas não podem autenticar, receber uma nova conta ou continuar usando sessões; desativar uma pessoa também desativa sua conta vinculada.
- Senhas novas são codificadas com BCrypt. Na autenticação, credenciais inválidas ou usuário inativo recebem a mesma mensagem para não revelar qual dado falhou. Senhas antigas sem hash são atualizadas para BCrypt após autenticação bem-sucedida.
- A recuperação de senha guarda o hash do código temporário, aplica expiração, intervalo entre envios e limite de tentativas, invalida o código após validá-lo e revoga as sessões quando a nova senha é salva.
- A remoção de usuários, pessoas, planos, pagamentos e fichas é, em geral, lógica: o registro é marcado como inativo em vez de apagado fisicamente. Exercícios são removidos fisicamente do catálogo; itens de fichas guardam um snapshot e deixam a referência ao exercício vazia, preservando os treinos existentes.
- Um aluno não pode receber outro vínculo de plano ativo enquanto já possuir um ativo; a regra é protegida no service e por índice parcial PostgreSQL. O vencimento é calculado com a duração do plano.
- Um pagamento precisa estar associado a uma matrícula ativa, ter valor positivo e usar uma forma enum. A data pode ser preenchida com a data atual. Pagamentos parciais permanecem no ciclo corrente; quando um ciclo do mesmo plano já está quitado, a próxima renovação cria outro ciclo e preserva o tempo restante. Ciclo vencido ou troca de plano encerra o vínculo anterior e cria outro.
- Uma ficha exige aluno e descrição. Itens novos se relacionam a exercícios ativos; se o exercício for removido do catálogo depois, o item mantém o ID histórico, nome e grupo muscular sem depender da entidade removida.
- O acesso é liberado somente para aluno ativo, matrícula vigente e total de pagamentos ativos associados àquela matrícula que cubra o valor do plano. A migração inicial remove pagamentos legados; os pagamentos registrados depois dela ficam associados ao ciclo correspondente.

## Divisão por módulo

- **`pessoa`:** cadastro, pesquisa, atualização e desativação de pessoas.
- **`usuario`:** cadastro, autenticação, recuperação de senha, perfil, sessão e telas de alunos/administradores.
- **`plano`:** catálogo de planos.
- **`planoaluno`:** contratação/vínculo entre aluno e plano.
- **`pagamento`:** registro, atualização e estorno lógico de pagamentos.
- **`exercicio`:** catálogo de exercícios.
- **`fichatreino`:** fichas de treino e itens associados.
- **`controleacesso`:** decisão de liberação com base em plano e pagamentos.

## DTOs por entidade

Cada entidade JPA tem DTOs próprios de entrada e saída. Os DTOs de criação não recebem o ID gerado pelo banco; os vínculos com outras entidades são representados por IDs nos requests e por resumos nos responses.

O DTO completo `PessoaGetResponseDto`, usado em `/api/pessoas`, inclui CPF e `tipoPessoa` (`ALUNO` ou `ADMINISTRADOR`). O DTO resumido `PessoaResumoResponseDto`, usado em relações aninhadas, contém somente ID e nome. A senha só aparece nos requests necessários para cadastro, atualização ou autenticação; nunca faz parte dos DTOs de resposta.

| Entidade | Requests | Responses |
|---|---|---|
| `Pessoa` | `PessoaPostRequestDto`, `PessoaPutRequestDto` | `PessoaGetResponseDto`, `PessoaResumoResponseDto` |
| `Usuario` | `UsuarioPostRequestDto`, `UsuarioPutRequestDto`, `UsuarioAutenticacaoRequestDto` | `UsuarioGetResponseDto`, `UsuarioAutenticacaoResponseDto` |
| `Plano` | `PlanoPostRequestDto`, `PlanoPutRequestDto` | `PlanoGetResponseDto`, `PlanoResumoResponseDto` |
| `PlanoAluno` | `PlanoAlunoPostRequestDto`, `PlanoAlunoPutRequestDto` | `PlanoAlunoGetResponseDto` |
| `Pagamento` | `PagamentoPostRequestDto` (matrícula existente ou fluxo aluno/plano), `PagamentoPutRequestDto` | `PagamentoGetResponseDto` |
| `Exercicio` | `ExercicioPostRequestDto`, `ExercicioPutRequestDto` | `ExercicioGetResponseDto`, `ExercicioResumoResponseDto` |
| `FichaTreino` | `FichaTreinoPostRequestDto`, `FichaTreinoPutRequestDto` | `FichaTreinoGetResponseDto` |
| `ItemFicha` | `ItemFichaRequestDto` (dentro de uma ficha) | `ItemFichaResponseDto` |

O mapper `ObjectMapperUtil` converte entidades e DTOs. Os controllers REST resolvem IDs de associação antes da persistência; pagamentos recebem sua matrícula e devolvem `aluno`, `plano` e `planoAluno`. `ItemFicha` é manipulado dentro de uma ficha; controle de acesso expõe uma consulta específica.

As regras acima vêm dos services existentes. Os testes em `src/test` cobrem controllers HTTP de usuários e domínios, além do mapper; o frontend não possui uma suíte automatizada configurada no `package.json`.
