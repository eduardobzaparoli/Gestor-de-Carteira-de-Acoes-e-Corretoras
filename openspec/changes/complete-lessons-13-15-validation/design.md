## Context

O projeto já usa Spring Security com JWT HS256, papéis `INVESTOR` e `ADMIN`, BCrypt, Flyway, testes H2/PostgreSQL e JaCoCo. Ver [proposal.md](proposal.md). A autorização financeira do investidor é intencionalmente privada e não deve ser trocada pela matriz didática do sistema de produtos.

## Goals / Non-Goals

**Goals:** Conferir os itens obrigatórios das três aulas, cobrir lacunas reais em testes, gerar um roteiro reproduzível, registrar verificações e proteger o login após erros repetidos de senha conforme o pedido posterior do usuário.

**Non-Goals:** Alterar os papéis existentes, adicionar as demais funcionalidades opcionais de produção, fabricar histórico de TDD para código anterior ou rodar testes destrutivos no banco com dados do usuário.

## Decisions

1. Manter os contratos existentes e documentar a correspondência entre aulas e projeto. Flyway substitui Liquibase; OpenAPI e guia da API substituem uma coleção Postman. Isso evita código duplicado e preserva os requisitos do produto.
2. Usar os testes existentes como evidência do comportamento atual; acrescentar testes de fronteira somente se a auditoria mostrar casos relevantes descobertos. Um teste que já passa não pode ser apresentado como evidência de RED.
3. Demonstrar a capacidade da suíte de detectar uma alteração proposital usando uma modificação temporária e reversível, com verificação antes e depois. A modificação não integra o resultado final.
4. Medir cobertura com `clean verify` e registrar números observados. Executar o perfil PostgreSQL somente em banco descartável e isolado.
5. Persistir na conta a contagem de senhas incorretas e o instante de liberação. Após cinco erros consecutivos, negar login por quinze minutos; a primeira tentativa após o prazo inicia nova contagem, e um login válido zera o histórico. Consultar a conta com bloqueio de escrita em uma transação que confirme o registro das falhas mesmo quando a resposta é de erro. A redefinição administrativa de senha também libera a conta.
6. Manter `401 INVALID_CREDENTIALS` para erros abaixo do limite. Durante o bloqueio, retornar JSON `429 LOGIN_TEMPORARILY_LOCKED`; a interface mostra instrução para tentar novamente mais tarde. O bloqueio afeta novos logins, sem revogar tokens já emitidos. Registrar testes de concorrência e de banco real para evitar contagens perdidas.

## Risks / Trade-offs

- [Atividade exige três ciclos TDD em funcionalidades já concluídas] → Registrar apenas ciclos realmente executados nesta change; não inventar evidências passadas.
- [Testes de integração podem apagar dados] → Usar H2 em memória e PostgreSQL descartável identificado antes de iniciar o perfil correspondente.
- [Cobertura elevada pode mascarar testes fracos] → Exigir asserções de comportamento, fronteiras e demonstração de mutação detectada.
- [Alguém pode bloquear a conta de outra pessoa ao tentar senhas erradas] → Limitar a duração a quinze minutos e não revelar quantas tentativas restam; não aplicar bloqueio permanente.
