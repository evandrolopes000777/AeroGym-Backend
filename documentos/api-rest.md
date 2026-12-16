# API REST

## Endereço base e autenticação

O endereço local padrão é `http://localhost:8080`. Os contratos HTTP usam DTOs, sem expor diretamente entidades JPA.

`POST /api/usuarios/autenticar` recebe e-mail e senha e não exige token. A resposta contém os dados públicos do usuário e um token. As demais rotas exigem `Authorization: Bearer <token>`. Ações de escrita e consultas administrativas exigem perfil `ADMIN`; alunos podem consultar os próprios planos, pagamentos, fichas e situação de acesso. Os tokens são armazenados como hash no PostgreSQL e expiram após 12 horas por padrão; o prazo pode ser alterado com `AEROGYM_SESSION_TTL`. Também são revogados no logout ou quando a conta é alterada/desativada. Se a conta estiver inativa ou a sessão expirada, o token é recusado.

## Paginação

As listagens principais aceitam `page`, `size` e `sort`, usando o formato do Spring Data. `page` começa em zero; `size` define quantos itens vêm na página e `sort` aceita propriedade e direção, por exemplo `sort=nome,asc`. Ao enviar qualquer um desses parâmetros, a resposta inclui `content` e metadados como `totalElements`, `totalPages`, `number` e `size`. Sem eles, a resposta permanece como uma lista JSON para compatibilidade com clientes existentes.

Exemplo: `GET /api/pessoas?page=0&size=10&sort=nome,asc`. Filtros existentes, como `nome` e `incluirInativos`, continuam aplicados junto com a paginação.

## Rotas

| Método | Rota | Acesso | Resultado esperado |
|---|---|---|---|
| `POST` | `/api/usuarios/autenticar` | Público | 200 com usuário e token |
| `POST` | `/api/usuarios/recuperacao-senha/solicitar` | Público | 202; resposta neutra com ou sem conta cadastrada |
| `POST` | `/api/usuarios/recuperacao-senha/validar` | Público | 200 com token temporário de redefinição após validar o código |
| `POST` | `/api/usuarios/recuperacao-senha/redefinir` | Público | 204 após redefinir a senha e revogar as sessões anteriores |
| `GET` | `/api/usuarios` | Administrador | 200 com lista de usuários ativos |
| `GET` | `/api/usuarios/{id}` | Administrador | 200 com usuário; 404 se ausente |
| `POST` | `/api/usuarios` | Administrador | 201, cabeçalho `Location` e usuário criado |
| `POST` | `/api/usuarios/alunos` | Administrador | Cria os dados pessoais e a conta do aluno na mesma operação |
| `PUT` | `/api/usuarios/{id}` | Administrador | 200 com dados atualizados |
| `DELETE` | `/api/usuarios/{id}` | Administrador | 204 após desativação lógica; para aluno, desativa também a pessoa associada |
| `DELETE` | `/api/usuarios/{id}/aluno` | Administrador | Desativa conta e pessoa do aluno na mesma transação e revoga suas sessões |
| `DELETE` | `/api/usuarios/sessao` | Token da sessão | 204 após revogação |

A recuperação usa um código de seis dígitos enviado por e-mail. O código expira em dez minutos, permite até cinco tentativas e é invalidado após a validação; o token de redefinição também é temporário e só pode ser usado uma vez. Novos envios para a mesma conta têm intervalo mínimo de um minuto.

### Pessoas

| Método | Rota | Acesso | Resultado esperado |
|---|---|---|---|
| `GET` | `/api/pessoas` | Administrador | 200 com pessoas ativas |
| `GET` | `/api/pessoas/cep/{cep}` | Administrador | Consulta o endereço do CEP no ViaCEP |
| `GET` | `/api/pessoas/{id}` | Administrador | 200 ou 404 |
| `POST` | `/api/pessoas` | Administrador | 201; `tipoPessoa` cria `ALUNO` ou `ADMINISTRADOR` |
| `PUT` | `/api/pessoas/{id}` | Administrador | 200 |
| `DELETE` | `/api/pessoas/{id}` | Administrador | 204 após desativação da pessoa, conta associada e sessões |

### Planos, exercícios e vínculos

| Método | Rota | Acesso | Resultado esperado |
|---|---|---|---|
| `GET` | `/api/planos`, `/api/planos/{id}` | Sessão válida | Lista ou consulta plano ativo |
| `POST`, `PUT`, `DELETE` | `/api/planos`, `/api/planos/{id}` | Administrador | Cria, atualiza ou desativa plano |
| `GET` | `/api/exercicios`, `/api/exercicios/{id}` | Sessão válida | Lista ou consulta exercício ativo |
| `POST`, `PUT`, `DELETE` | `/api/exercicios`, `/api/exercicios/{id}` | Administrador | Cria e atualiza exercício; `DELETE` remove do catálogo e preserva os dados nas fichas existentes |
| `GET` | `/api/planos-alunos` | Administrador | Lista vínculos ativos |
| `GET` | `/api/planos-alunos/aluno/{alunoId}` | Administrador ou o próprio aluno | Lista vínculos do aluno |
| `GET` | `/api/planos-alunos/{id}` | Administrador ou o próprio aluno | Consulta vínculo |
| `POST`, `PUT`, `DELETE` | `/api/planos-alunos`, `/api/planos-alunos/{id}` | Administrador | Cria, atualiza ou encerra vínculo |

### Pagamentos, fichas e acesso

| Método | Rota | Acesso | Resultado esperado |
|---|---|---|---|
| `GET` | `/api/pagamentos` | Administrador | Lista pagamentos ativos; `?incluirInativos=true` inclui estornados |
| `GET` | `/api/pagamentos/aluno/{alunoId}` | Administrador ou o próprio aluno | Lista pagamentos ativos do aluno; `?incluirInativos=true` inclui estornados |
| `GET` | `/api/pagamentos/{id}` | Administrador ou o próprio aluno | Consulta pagamento |
| `POST` | `/api/pagamentos` | Administrador | Registra pagamento com `planoAlunoId` existente |
| `PUT`, `DELETE` | `/api/pagamentos/{id}` | Administrador | Atualiza dados do pagamento ou estorna |
| `POST` | `/api/pagamentos/com-plano` | Administrador | Registra pagamento e abre/renova a matrícula na mesma transação |
| `GET` | `/api/fichas-treino` | Administrador | Lista fichas ativas |
| `GET` | `/api/fichas-treino/aluno/{alunoId}` | Administrador ou o próprio aluno | Lista fichas do aluno |
| `GET` | `/api/fichas-treino/aluno/{alunoId}/atual` | Administrador ou o próprio aluno | Consulta ficha mais recente ativa |
| `GET` | `/api/fichas-treino/{id}` | Administrador ou o próprio aluno | Consulta ficha e itens |
| `POST`, `PUT`, `DELETE` | `/api/fichas-treino`, `/api/fichas-treino/{id}` | Administrador | Cria, atualiza ou desativa ficha |
| `GET` | `/api/programacoes-semanais/aluno/{alunoId}` | Administrador ou o próprio aluno | Consulta a programação dos sete dias |
| `PUT` | `/api/programacoes-semanais/aluno/{alunoId}` | Administrador | Cria ou atualiza a programação semanal |
| `GET` | `/api/controle-acesso/aluno/{alunoId}` | Administrador ou o próprio aluno | Informa se o acesso está liberado e o motivo |

IDs de relações são enviados nos DTOs de entrada. Por exemplo, vínculo aluno-plano recebe `alunoId` e `planoId`; ficha recebe `alunoId` e itens com `exercicioId`. A API resolve esses IDs para as entidades correspondentes antes de salvar. Ao editar uma ficha com exercícios já removidos do catálogo, os campos opcionais `nomeExercicio` e `grupoMuscularExercicio` mantêm os dados históricos; eles não permitem adicionar exercícios removidos a fichas novas.

Na atualização de matrícula, o backend mantém o vínculo ativo, atualiza plano/data de início e recalcula o vencimento pela duração do plano. Uma matrícula que já tem pagamentos não pode ser transferida para outro aluno ou plano. Para encerrar o vínculo, use `DELETE`. A renovação de um ciclo quitado cria uma nova matrícula ativa e mantém a anterior no histórico.

A consulta `/api/pessoas/cep/{cep}` aceita oito dígitos, com ou sem hífen, e retorna os dados de endereço disponibilizados pelo ViaCEP. O serviço externo pode ser configurado pela variável `VIACEP_BASE_URL`; CEP inválido retorna 400, CEP inexistente retorna 404 e falha de comunicação retorna 502.

## Corpos de requisição

Os campos `email` em cadastro, atualização e autenticação devem conter um endereço válido. O backend remove espaços externos e converte o valor para minúsculas antes de verificar unicidade e persistir.

Autenticação:

```json
{
  "email": "admin@exemplo.com",
  "senha": "senha-configurada"
}
```

Criação:

```json
{
  "email": "aluno@exemplo.com",
  "senha": "senha-forte",
  "perfil": "ALUNO",
  "pessoaId": 8
}
```

Cadastro integrado de aluno:

```json
{
  "nome": "Ana Silva",
  "cpf": "12345678901",
  "telefone": "71999999999",
  "dataNascimento": "2000-01-01",
  "email": "ana.silva@exemplo.com",
  "senha": "senha-forte"
}
```

O ID do usuário não é aceito no cadastro porque é gerado pelo banco. `pessoaId` aponta para uma pessoa já cadastrada. Na atualização, `senha` e `pessoaId` podem ser omitidos para preservar os valores atuais; uma senha em branco não troca a senha existente.

## Respostas e segurança

As respostas de usuário incluem `id`, `email`, `perfil`, `ativo` e um resumo da pessoa (`id` e `nome`). Não incluem senha nem hash. A autenticação responde com um objeto `usuario` e o campo `token`.

## Erros HTTP

`ApiExceptionHandler` padroniza as respostas com os campos `timestamp`, `status`, `error`, `mensagem` e `path`.

| Status | Caso típico |
|---|---|
| 400 | Dados ausentes ou regra de negócio inválida |
| 401 | Credenciais ausentes/inválidas ou sessão inválida/revogada |
| 403 | Token válido sem perfil de administrador |
| 404 | Usuário ou pessoa referenciada não encontrada |
| 409 | E-mail ou CPF duplicado |
| 502 | Serviço externo indisponível ou resposta inválida |
| 500 | Erro inesperado não classificado |

Um pagamento pertence a uma matrícula. `POST /api/pagamentos` recebe `planoAlunoId`; o fluxo integrado `/api/pagamentos/com-plano` recebe `alunoId` e `planoId`. Respostas incluem `planoAluno` e mantêm `aluno`/`plano` derivados do ciclo.

O controle de acesso também bloqueia alunos inativos ou inexistentes, matrículas ainda não iniciadas, planos vencidos e pendências financeiras. O total é calculado somente com pagamentos ativos associados à matrícula ativa.

O endpoint `POST /api/pagamentos/com-plano` recebe `alunoId`, `planoId`, `valor`, `dataPagamento` e `formaPagamento`. Cria uma matrícula quando não há ativa. Pagamentos parciais ficam no ciclo vigente; quando esse ciclo já está quitado, uma nova cobrança do mesmo plano encerra a matrícula anterior e inicia outro ciclo, preservando o tempo restante. Se o vínculo venceu ou o plano mudou, encerra o anterior e inicia outro ciclo. O pagamento e a matrícula são persistidos na mesma transação. `formaPagamento` aceita `DINHEIRO`, `PIX`, `CARTAO_CREDITO` ou `CARTAO_DEBITO`.

`Usuario.perfil` aceita `ADMIN` ou `ALUNO` e deve corresponder ao subtipo de pessoa associado. O request de criação de pessoa recebe `tipoPessoa` (`ADMINISTRADOR` ou `ALUNO`); respostas de pessoa trazem esse mesmo campo derivado do subtipo.

Os endpoints de `ItemFicha` são representados dentro do recurso de ficha de treino, pois o item depende da ficha e não possui operações REST independentes.

### Programação semanal

O `PUT /api/programacoes-semanais/aluno/{alunoId}` recebe os sete dias. Em cada dia, `treino: null` representa descanso; um objeto `treino` contém a descrição e os exercícios daquele dia. Se `fichaTreinoId` for enviado, a ficha atual é atualizada; se for omitido ou nulo, uma ficha é criada. Fichas antes vinculadas à programação e removidas de todos os dias são desativadas. A atualização das fichas e da programação ocorre na mesma transação. A consulta retorna os sete dias e, quando existir uma programação salva, os detalhes das fichas e exercícios selecionados.

```json
{
  "dias": [
    {
      "diaSemana": "SEGUNDA",
      "treino": {
        "fichaTreinoId": 12,
        "descricao": "Treino de Segunda-feira",
        "itens": [
          { "exercicioId": 4, "series": 3, "repeticoes": 12, "carga": 20 }
        ]
      }
    },
    { "diaSemana": "TERCA", "treino": null },
    { "diaSemana": "QUARTA", "treino": null },
    { "diaSemana": "QUINTA", "treino": null },
    { "diaSemana": "SEXTA", "treino": null },
    { "diaSemana": "SABADO", "treino": null },
    { "diaSemana": "DOMINGO", "treino": null }
  ]
}
```
