# Validação das Aulas 13 a 15 no Bom Investidor

Este guia relaciona os requisitos e as atividades avaliativas das três aulas ao projeto real. Os nomes `Produto`, `Usuario`, `USER` e `Liquibase` dos exemplos do professor correspondem, aqui, a carteiras/ativos/corretoras, `UserEntity`, `INVESTOR` e Flyway. O [product-spec](product-spec.md) determina que o administrador gerencie contas, sem acessar dados financeiros privados. Por isso, **não** é correto conceder a ele escrita nas carteiras dos investidores só para copiar a matriz do exemplo.

## Aula 13 — Login e JWT

| Exigência | Implementação e evidência |
| --- | --- |
| Usuário persistido e migração versionada | `UserEntity`, `UserRepository` e migrações em `src/main/resources/db/migration`; o projeto já usa Flyway. |
| Senha protegida | `PasswordEncoder` com BCrypt no cadastro, na alteração e na redefinição; DTOs de resposta não expõem hash. |
| Login e JWT stateless | `AuthService`, `AuthController` e configuração de segurança; HS256, emissor e expiração validados. |
| Rotas protegidas e respostas 401/403 | `SecurityConfig`, anotações `@PreAuthorize` e tratamento JSON centralizado. |
| Quatro ou mais testes de integração | `AuthenticationIntegrationTests` cobre login válido, senha incorreta, token ausente, adulterado, expirado e sem papel suficiente; `AdminUserIntegrationTests` complementa. |
| Coleção Postman ou equivalente | Contratos e exemplos em [Guia da API](api-guide.md), Swagger UI e README. |
| JWT sem dados sigilosos | O payload de um JWT é legível por quem tem o token. A assinatura protege integridade, não confidencialidade; por isso carrega identificador e papel, sem senha, hash, e-mail ou valores financeiros. |
| Diferença entre 401 e 403 | `401`: não há autenticação válida. `403`: há autenticação válida, mas o papel não permite a ação. |

**Adaptação das rotas públicas:** além do login, o cadastro inicial do investidor, a documentação e o health check são públicos por decisão do produto. Demais rotas de negócio exigem JWT. A regra didática “somente login público” não deve quebrar essas jornadas aprovadas.

**Checklist operacional:** `.env` é ignorado pelo Git; confirme com `git check-ignore .env`. Escolha um `JWT_SECRET` aleatório de pelo menos 32 bytes, diferente em cada ambiente; não publique nem copie o valor para o repositório. Em implantação, confirme HTTPS no ponto de entrada. O código não pode atestar a configuração de um ambiente externo. Os testes de integração verificam BCrypt e respostas 401/403. Para inspecionar o hash no banco descartável, consulte a coluna `password_hash` de `users` sem divulgar seu conteúdo.

## Aula 14 — Papéis e autorização

| Ação | Visitante | Investidor | Administrador |
| --- | --- | --- | --- |
| Login e cadastro inicial | Permitido | Permitido | Permitido |
| Ler e alterar os próprios dados e investimentos | Negado | Permitido | Negado |
| Gerenciar contas e papéis | Negado | Negado | Permitido |

`@EnableMethodSecurity` ativa a proteção. `@PreAuthorize("hasRole('ADMIN')")` fica no controller administrativo, cobrindo todos os seus métodos; `@PreAuthorize("hasRole('INVESTOR')")` fica nos controllers de recursos financeiros e no método de edição do próprio perfil. A cadeia HTTP também exige autenticação nas rotas privadas. Essa combinação impede acesso indevido antes de chegar à regra de negócio e mantém visível o papel exigido em cada grupo de operações.

A **autorização horizontal** é feita no Service: o UUID do proprietário vem do `sub` do JWT e as consultas/alterações de carteiras, corretoras, ativos e lançamentos verificam esse proprietário. Conhecer o UUID de outro investidor não dá acesso aos seus dados. Nenhum DTO de resposta inclui senha ou hash. A exclusão administrativa desativa a conta; há proteção do último administrador ativo. A aplicação consulta o estado atual da conta, de modo que desativação ou mudança de papel também afete tokens emitidos anteriormente. `AdminUserIntegrationTests`, `InvestorProfileIntegrationTests` e os testes de recursos cobrem permissões e negações, inclusive 200, 401 e 403.

**Adaptação da atividade:** “ADMIN escreve dados de negócio, USER só lê” descreve o produto fictício da aula. Neste produto, `INVESTOR` escreve apenas os próprios dados, e `ADMIN` escreve apenas a gestão de usuários. Preservar esse isolamento é requisito do sistema.

## Aula 15 — Testes, TDD e cobertura

O projeto usa JUnit 5 e Mockito para isolar repositório/encoder em testes de serviço. Os testes de integração usam Spring MVC, segurança e H2 reais; o perfil PostgreSQL verifica as migrações e persistência no banco correspondente. Os mocks representam **dependências** do Service, não a classe sob teste. `AdminUserServiceTests` verifica cadastro, continuidade administrativa, alteração e senha. Os valores de fronteira **7, 8, 72 e 73 caracteres** cobrem a política de tamanho de senha: 7/73 devem falhar sem persistência; 8/72 devem aceitar e salvar hash. Os testes que já existiam para autenticação e perfil cobrem caminhos de sucesso e erro.

JaCoCo é executado por `./mvnw.cmd -B -Prelease-h2 clean verify` no Windows (ou `./mvnw -B -Prelease-h2 clean verify` em Unix). O relatório fica em `target/site/jacoco/index.html`; confira as colunas **Lines** e **Branches** na visão geral e em `AdminUserService`. O `pom.xml` exige no mínimo **92% de linhas** e **68% de ramos**, acima dos 80% e 55% usados como referência didática. A configuração não foi reduzida, e não foram adicionadas exclusões. A CI já executa H2 e PostgreSQL e publica o relatório JaCoCo. As execuções desta change estão registradas abaixo.

O pedido posterior de proteção contra senhas incorretas criou três comportamentos novos, desenvolvidos em ciclos **Red → Green → Refactor** nesta change:

| Ciclo | RED observado antes da implementação | GREEN observado depois | Refatoração |
| --- | --- | --- | --- |
| Contagem da primeira falha | `AuthServiceTests#recordsFirstWrongPasswordForExistingAccount`: esperado `1`, obtido `0` | Mesmo teste passou com a gravação da falha | Extraído `serviceAt(Instant)` para reutilizar a criação do serviço nos testes de tempo. |
| Bloqueio na quinta falha | `AuthServiceTests#locksAccountAfterFifthWrongPassword`: esperado prazo `2026-08-25T12:15:00Z`, obtido `null` | Mesmo teste passou com bloqueio de 15 minutos | A asserção foi fortalecida para exigir `LoginTemporarilyLockedException`, além de conferir o prazo. |
| Desbloqueio na redefinição administrativa | `AdminUserServiceTests#resettingPasswordAlsoUnlocksLogin`: esperado `0` falhas, obtido `5` | Mesmo teste passou quando a redefinição passou a limpar o estado de bloqueio | A liberação reutiliza o método `clearLoginFailures()` já usado no login válido. |

Os testes anteriores da aplicação continuam sendo evidência de comportamento, mas não são apresentados como ciclos TDD históricos. A demonstração de mutação abaixo é uma verificação separada da capacidade de detecção da suíte.

### Evidência desta change

| Verificação | Resultado |
| --- | --- |
| Testes de fronteira da senha | `AdminUserServiceTests`: 9 testes passaram, incluindo 7, 8, 72 e 73 caracteres. |
| Mutação proposital | Trocar temporariamente o limite mínimo de `< 8` para `< 7` fez o caso de 7 caracteres falhar (`1` falha em `2` invocações parametrizadas). A regra original foi restaurada, sem diff no código de produção. |
| Verificação anterior ao bloqueio | H2: 225 testes, 3 ignorados; **92,38% de linhas**, **68,44% de ramos**. PostgreSQL descartável: 225 testes, nenhum ignorado; **92,42% de linhas**, **68,61% de ramos**. |
| Bloqueio de login no H2 | `mvn.cmd -B -Prelease-h2 clean verify`: **234 testes, 0 falhas, 0 erros, 4 ignorados** (perfil PostgreSQL), `BUILD SUCCESS`, portão JaCoCo aprovado. A migração V3 passou tanto em banco vazio quanto em tabela de usuários existente. |
| Bloqueio de login no PostgreSQL | `mvn.cmd -B -Prelease-postgres clean verify` em contêiner `postgres:16` isolado em `127.0.0.1:15439`: **234 testes, 0 falhas, 0 erros, 0 ignorados**, `BUILD SUCCESS`. JaCoCo: **92,50% de linhas** (2.442/2.640) e **68,95% de ramos** (815/1.182). O teste concorrente confirmou três falhas persistidas sem perda de contagem. O contêiner de teste foi removido após a execução; os demais não foram alterados. |
| Interface | 9 testes direcionados passaram; lint e build passaram. A formatação dos três arquivos alterados foi conferida com Prettier; o `format:check` global já acusa 51 arquivos do frontend, inclusive arquivos fora desta change. |

## Roteiro curto de apresentação

1. Mostre as migrações do usuário, a configuração de BCrypt/JWT, o `.env` ignorado e a documentação Swagger. Não exponha segredo nem token completo.
2. Faça login com conta de investidor e use `/api/auth/me`: `200`. As primeiras quatro senhas erradas recebem `401`; a quinta e as tentativas durante os 15 minutos seguintes recebem `429 LOGIN_TEMPORARILY_LOCKED`. Repita sem token, com token adulterado e expirado: `401`. Use a conta investidora em `/api/admin/users`: `403`. Use uma conta administradora: acesso permitido. Em seguida, tente acessar uma carteira de outro investidor e observe a proteção horizontal.
3. Demonstre criação e desativação de conta, resposta sem hash e impossibilidade de desativar o último administrador. Explique a separação de papéis desta aplicação.
4. Execute `./mvnw.cmd -B -Prelease-h2 clean verify`, abra o relatório JaCoCo e mostre o portão de linhas/ramos. Mostre os testes de fronteira, os três ciclos TDD registrados nesta change e a falha observada na mutação controlada.

O bloqueio após muitas senhas incorretas foi incluído por pedido posterior do usuário. MFA, recuperação de senha, refresh/revogação de tokens, provedor externo, limite geral de requisições por IP e auditoria de segurança permanecem fora desta change. A configuração de HTTPS e segredos por ambiente deve ser verificada no ambiente de implantação.
