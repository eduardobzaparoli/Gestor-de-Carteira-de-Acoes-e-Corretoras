## Why

As Aulas 13, 14 e 15 exigem demonstrações de autenticação, autorização e qualidade além da implementação em si. O núcleo já existe, mas a avaliação precisa de uma conferência rastreável de cada requisito e de evidência reproduzível das atividades de teste.

## What Changes

- Conferir cada requisito obrigatório das três aulas contra código, testes, documentação e execução.
- Acrescentar testes de fronteira ou de segurança apenas onde a auditoria encontrar uma lacuna concreta.
- Registrar evidência honesta de ciclos TDD executados nesta change e de um teste que detecta mutação proposital, sem atribuir ciclos retrospectivos a trabalho anterior.
- Documentar o roteiro de demonstração adaptado aos papéis `INVESTOR` e `ADMIN`, ao Flyway e aos endpoints reais.
- Executar a suíte e o portão JaCoCo; validar PostgreSQL apenas com banco descartável.
- Bloquear temporariamente o login após falhas repetidas de senha para uma conta existente, com liberação automática e mensagem clara na interface.

## Capabilities

### New Capabilities

Nenhuma. Esta change trata de verificação, testes e documentação do comportamento já especificado.

### Modified Capabilities

- `user-authentication`: limitar tentativas de senha por conta, persistir o bloqueio e permitir novo login após o prazo.

## Impact

Testes de autenticação e administração, documentação de avaliação e artefatos desta change. O pedido posterior do usuário inclui explicitamente proteção contra senhas incorretas repetidas; isso altera o login, exige migração de banco e resposta específica à interface. As demais evoluções opcionais das aulas continuam fora do escopo. Não são necessárias novas dependências.
