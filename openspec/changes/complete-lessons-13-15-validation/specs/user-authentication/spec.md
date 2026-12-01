## MODIFIED Requirements

### Requirement: Autenticação por credenciais
O sistema SHALL disponibilizar `POST /api/auth/login` para autenticar um usuário ativo por e-mail e senha e, em caso de sucesso, emitir um token JWT do tipo Bearer com expiração configurável. O sistema MUST contar falhas consecutivas de senha de contas existentes e impedir novos logins por quinze minutos depois de cinco falhas, inclusive sob requisições concorrentes e reinício da aplicação. O bloqueio MUST afetar somente novos logins; tokens já emitidos continuam sujeitos às regras existentes de expiração, estado e papel.

#### Scenario: Login realizado com sucesso
- **WHEN** um usuário ativo informa e-mail normalizado para uma conta existente e a senha correta sem bloqueio vigente
- **THEN** o sistema responde com status `200`, token JWT, tipo `Bearer`, instante de expiração e dados públicos do usuário, e zera as falhas anteriores

#### Scenario: E-mail inexistente
- **WHEN** uma pessoa tenta entrar com um e-mail não cadastrado
- **THEN** o sistema responde com status `401` e código `INVALID_CREDENTIALS`

#### Scenario: Senha incorreta
- **WHEN** uma pessoa informa a senha incorreta de uma conta existente nas primeiras quatro falhas consecutivas
- **THEN** o sistema responde com o mesmo status `401`, código e mensagem usados para e-mail inexistente, sem emitir token

#### Scenario: Quinta senha incorreta
- **WHEN** uma conta existente recebe a quinta tentativa consecutiva com senha incorreta
- **THEN** o sistema registra um bloqueio de quinze minutos e responde com status `429` e código `LOGIN_TEMPORARILY_LOCKED`, sem emitir token

#### Scenario: Tentativa durante o bloqueio
- **WHEN** uma pessoa informa até mesmo a senha correta para uma conta com bloqueio vigente
- **THEN** o sistema responde com status `429` e código `LOGIN_TEMPORARILY_LOCKED`, sem emitir token nem prolongar o prazo

#### Scenario: Liberação após o prazo
- **WHEN** o prazo de bloqueio terminou e o usuário ativo informa a senha correta
- **THEN** o sistema permite o login e zera o histórico de falhas

#### Scenario: Novo erro após o prazo
- **WHEN** o prazo de bloqueio terminou e a próxima tentativa contém senha incorreta
- **THEN** a tentativa inicia uma nova contagem em um e recebe `401 INVALID_CREDENTIALS`

#### Scenario: Redefinição administrativa da senha
- **WHEN** um administrador redefine a senha de uma conta temporariamente bloqueada
- **THEN** a contagem e o bloqueio são removidos e a nova senha pode ser usada imediatamente

#### Scenario: Conta inativa tenta entrar
- **WHEN** uma pessoa informa as credenciais corretas de uma conta inativa
- **THEN** o sistema responde com status `401` e código `ACCOUNT_INACTIVE`, sem emitir token
