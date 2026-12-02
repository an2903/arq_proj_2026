# 0002. Utilizar MongoDB para logs de eventos e notificações pendentes

## Status
Aceito, 10/11/2026

## Contexto
O sistema precisa registar auditorias, o histórico de alterações das propostas e as notificações que ficaram pendentes devido à abertura do disjuntor. O banco relacional principal (PostgreSQL) garante a forte consistência ACID das entidades transacionais de negócio (usuários, itens e propostas), mas tabelas de logs em grande volume ou com estruturas altamente dinâmicas podem sobrecarregar o modelo relacional rígido.

## Alternativas consideradas
* **Tudo no PostgreSQL:** Guardar os logs em tabelas relacionais ou utilizar colunas do tipo JSONB. Foi descartado para evitar misturar a carga transacional crítica do negócio com o alto volume de escritas de auditoria e logs de eventos.
* **Arquivos de texto locais (Logback/SLF4J):** Gravar os registos apenas em arquivos `.log` no servidor. Foi descartado porque impossibilitaria a consulta estruturada desses dados via API (como o endpoint de consulta de logs que construímos para o MongoDB).

## Decisão
Utilizar um banco de dados NoSQL orientado a documentos (**MongoDB**) exclusivamente para a camada de auditoria, histórico de eventos de log e persistência das notificações pendentes.

## Consequências
* **Positivo:** Flexibilidade total de esquema para documentos JSON, isolamento perfeito entre os dados relacionais do negócio e os logs, e facilidade de consulta rápida pela API.
* **Negativo:** Aumento da complexidade operacional, exigindo gerir e subir dois motores de banco de dados distintos (PostgreSQL e MongoDB) simultaneamente no ambiente de desenvolvimento e produção.