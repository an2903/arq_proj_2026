# 0003. Implementar Circuit Breaker customizado com padrão Decorator em vez de Resilience4j

## Status
Aceito, 10/11/2026

## Contexto
Para garantir a tolerância a falhas na comunicação com o serviço externo de notificações, a aplicação precisava de um mecanismo de proteção contra falhas em cascata (Circuit Breaker) aliado a tentativas automáticas (Retry). Embora existam bibliotecas de mercado consolidadas para esse fim, a arquitetura exigia transparência total e domínio explícito sobre os estados do circuito (Fechado, Aberto e Meio-Aberto).

## Alternativas consideradas
* **Resilience4j / Spring Cloud Circuit Breaker:** Biblioteca padrão da indústria, altamente robusta e testada. Foi descartada nesta fase por motivos pedagógicos e arquiteturais, pois a sua utilização geraria uma caixa-preta que ocultaria a implementação dos padrões de projeto estudados.
* **Sem proteção (Chamadas diretas):** Continuar chamando o serviço externo sem resiliência. Foi descartado pois causaria travamentos e falhas em cascata na aplicação sempre que o serviço externo ficasse instável ou fora do ar.

## Decisão
Desenvolver uma implementação própria do padrão **Circuit Breaker** utilizando o padrão **Decorator** em conjunto com a porta de notificação (`NotificacaoPort`).

## Consequências
* **Positivo:** Domínio absoluto sobre a máquina de estados do disjuntor, código limpo e modular alinhado à Arquitetura Hexagonal, e ausência de dependências externas pesadas.
* **Negativo:** A manutenção de toda a lógica de contagem de falhas, temporizadores de reset e controle de concorrência passa a ser de responsabilidade do próprio código do projeto.