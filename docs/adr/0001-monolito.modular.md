# 0001. Manter arquitetura de Monolito Modular em vez de Microsserviços

## Status
Aceito, 10/11/2026

## Contexto
O projeto Trokr é desenvolvido por uma única pessoa e possui uma carga de uso pequena e homogênea. Dividir a aplicação em microsserviços distribuídos exigiria infraestrutura complexa de rede, mensageria, service discovery, API Gateway e rastreamento distribuído, o que traria um custo operacional insustentável para o escopo e o tamanho da equipe atual.

## Alternativas consideradas
* **Microsserviços:** Desacoplar cada domínio (Itens, Propostas, Usuários, Notificações) em processos independentes com bancos de dados separados. Foi descartado pois introduziria os três grandes problemas da distribuição (falhas de rede, consistência eventual com Sagas e problemas de idempotência) sem trazer nenhum benefício prático para um time unipessoal e uma carga reduzida.
* **Monolito acoplado tradicional:** Um único bloco sem fronteiras claras entre os pacotes. Foi descartado porque dificultaria a manutenção e impediria a evolução limpa da arquitetura hexagonal.

## Decisão
Manter o Trokr como um **Monolito Modular**, estruturando os componentes internos com fronteiras bem definidas (utilizando Portas e Adaptadores, eventos de domínio e módulos isolados), rodando em um único processo e deploy.

## Consequências
* **Positivo:** Simplicidade extrema para rodar (Docker Compose limpo), transações ACID nativas com o banco relacional e facilidade de depuração e testes locais.
* **Negativo:** Toda a aplicação escala junta e um erro crítico em memória pode derrubar o processo inteiro. Caso o sistema cresça no futuro e ganhe times dedicados ou cargas assimétricas, as fronteiras modulares já estabelecidas permitirão realizar o corte para microsserviços com menor esforço.