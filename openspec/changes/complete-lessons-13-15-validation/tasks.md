## 1. Auditoria das aulas

- [x] 1.1 Relacionar todos os requisitos e atividades obrigatórios das Aulas 13, 14 e 15 com evidência no projeto, distinguindo adaptações legítimas e itens ainda não demonstrados.
- [x] 1.2 Identificar casos críticos sem teste de fronteira e selecionar cobertura adicional relevante, sem criar funcionalidades opcionais.

## 2. Testes e evidências

- [x] 2.1 Acrescentar os testes relevantes identificados na auditoria e corrigir somente defeitos que esses testes comprovarem.
- [x] 2.2 Demonstrar que um teste detecta uma mutação proposital, registrar a falha e restaurar o código íntegro.
- [x] 2.3 Registrar ciclos TDD realmente executados nesta change, se houver comportamento novo necessário; apontar explicitamente a ausência de evidência retrospectiva quando não houver.

## 3. Validação e entrega

- [x] 3.1 Executar `clean verify` no H2, conferir JaCoCo e registrar testes, cobertura e limites.
- [x] 3.2 Validar PostgreSQL em banco descartável, sem tocar o banco de uso.
- [x] 3.3 Entregar roteiro de demonstração das três aulas, incluindo JWT, papéis, proteção horizontal, 401/403, senhas, migrações e cobertura.
- [x] 3.4 Validar a change no OpenSpec e conferir que não houve alterações de comportamento ou segredos versionados.

## 4. Proteção do login solicitada depois da auditoria

- [x] 4.1 Registrar no OpenSpec a regra de cinco erros, bloqueio temporário, liberação e respostas da API.
- [x] 4.2 Criar migração e persistência da contagem e do prazo de bloqueio com atualização segura sob concorrência.
- [x] 4.3 Implementar três ciclos TDD reais: contagem, bloqueio e liberação; guardar as falhas RED e resultados GREEN/REFACTOR.
- [x] 4.4 Testar a resposta JSON, persistência, concorrência e redefinição administrativa; traduzir a mensagem na tela de login.
- [x] 4.5 Executar H2 e PostgreSQL descartável, validar cobertura, documentação e OpenSpec.
