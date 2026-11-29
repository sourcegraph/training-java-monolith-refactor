# Big Bad Monolith - Evolucao de Software

Aplicacao Jakarta EE (Open Liberty) para gestao de horas faturaveis por cliente e categoria, evoluida a partir de um sistema legado monolitico JSP/JDBC com banco Apache Derby.

## Build e Testes
- Compilar e testar: ./gradlew build
- Apenas testes JUnit 5: ./gradlew test
- Gerar WAR: ./gradlew war

## Arquitetura
Sistema em modernizacao incremental sobre JDK 21 e arquitetura MVC/JSP, com documentacao em docs/ (DIAGNOSTICO_ARQUITETURA.md, DIAGRAMA_AS_IS.md, DIAGRAMA_TO_BE.md e PLANO_MODERNIZACAO.md) e utilitarios em util (DateTimeUtils).
