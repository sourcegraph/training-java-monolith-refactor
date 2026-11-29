# Plano de Modernização — Big Bad Monolith

## 1. Objetivo e escopo da modernização

Este plano orienta a evolução incremental do Big Bad Monolith a partir do diagnóstico arquitetural e dos diagramas AS-IS e TO-BE, preservando o funcionamento do sistema em Java, Apache Derby e Open Liberty e evitando alterações disruptivas sem validação prévia.

No âmbito da Função 1 (Analista de Engenharia Reversa e Arquitetura), a implementação de código fica estritamente restrita ao pacote `util` (`DateTimeUtils`), enquanto as demais camadas são documentadas e direcionadas para evolução coordenada com a equipe.

## 2. Premissas e restrições técnicas

- **Compatibilidade de ambiente:** manter execução no Open Liberty com Apache Derby e compatibilidade com as dependências existentes durante a transição.
- **Preservação de comportamento:** não alterar regras de negócio, fluxos de dados ou comportamentos observados na baseline sem critério explícito.
- **Escopo delimitado por função:** evitar modificações fora do pacote `util` na implementação da Função 1, registrando no plano as recomendações para as demais camadas.
- **Incrementalidade e rastreabilidade:** realizar mudanças pequenas, verificáveis e documentadas na pasta `docs/` e em pull requests focados.

## 3. Diretrizes de evolução por camada e componente

### Camada de apresentação (JSPs)
- Restringir as páginas JSP (`index.jsp`, `customers.jsp`, `users.jsp`, `categories.jsp`, `hours.jsp` e `reports.jsp`) à exibição dos dados preparados pelos controllers.
- Remover gradualmente a instanciação direta de DAOs, a abertura de conexões JDBC diretas (como em `reports.jsp`), o processamento de regras/cálculos e o uso de `double` para valores financeiros.
- Corrigir semântica de requisições que alteram estado (evitando operações destrutivas via GET).

### Camada de controle
- Introduzir controllers/servlets para receber requisições HTTP, ler e validar parâmetros básicos, acionar os serviços de domínio e encaminhar os resultados às views JSP.

### Camada de serviço
- Centralizar regras de negócio, validações e cálculos financeiros (`BigDecimal`) nos serviços de domínio.
- Reduzir o acoplamento direto com DAOs e evitar consultas repetitivas dentro de laços (como em `BillingService`).
- Substituir estruturas genéricas como `Map<String, Object>` por retornos estruturados mais claros e não exigir `DatabaseService` como serviço central obrigatório.

### Camada de persistência (DAOs) e conexões
- Desacoplar os DAOs da obtenção direta e estática de conexões por meio de um componente dedicado de acesso a conexões (`ConnectionProvider` / `DataSource`).
- Padronizar tratamento de exceções, validações defensivas, uso de `PreparedStatement` e explicitação de colunas nas consultas (evitando `SELECT *` e duplicação de código).
- Separar o gerenciamento de conexão da inicialização de schema, evitando duplicação de DDL e tratamento silencioso de falhas.

### Ciclo de vida (`StartupListener`) e entidades
- Manter o `StartupListener` coordenando a inicialização com chamada ao `DataInitializationService` e o encerramento de recursos de forma previsível, sem acoplar os DAOs ao ciclo de vida web.
- Revisar gradualmente as entidades (`User`, `Customer`, `BillingCategory` e `BillableHour`) quanto à consistência de dados e dependências de relógio/tipos temporais durante a evolução da base.

### Pacote utilitário (`util` — escopo de refatoração da Função 1)
- Refatorar `DateTimeUtils` preservando os métodos e comportamentos utilizados por `BillingService` (`getCurrentDateAndLog()` e `isWorkingDay()`), simplificando formatação, tratando valores nulos de forma previsível e removendo declarações ou sincronizações desnecessárias.
- A remoção de métodos sem chamadas identificadas deverá ocorrer somente após verificar sua necessidade para compatibilidade com outros componentes e requisitos do projeto.
- Avaliar o uso da API moderna `java.time` internamente sem migrar automaticamente toda a classe nem quebrar as assinaturas públicas, pois o `BillingService` utiliza tipos do Joda-Time; a prioridade deve ser preservar a compatibilidade com os chamadores existentes.
- Revisar efeitos colaterais de impressão direta no console durante o processamento de datas.

## 4. Documentação padronizada e cronograma de execução

### Artefatos documentais em `docs/`
- `docs/DIAGNOSTICO_ARQUITETURA.md`
- `docs/DIAGRAMA_AS_IS.md`
- `docs/DIAGRAMA_TO_BE.md`
- `docs/PLANO_MODERNIZACAO.md`
- `docs/TESTES_REFATORACAO.md`

### Fases de execução
- **Fase 1 — Levantamento, diagnóstico e diagramas (Sábado, 28/11):** concluir a engenharia reversa, consolidar `docs/DIAGNOSTICO_ARQUITETURA.md`, registrar `docs/DIAGRAMA_AS_IS.md` e `docs/DIAGRAMA_TO_BE.md` e publicar `docs/PLANO_MODERNIZACAO.md`.
- **Fase 2 — Refatoração do pacote `util` e testes iniciais (Sábado/Domingo, até o corte de domingo às 12h):** implementar a refatoração segura de `DateTimeUtils`, criar os testes unitários correspondentes e registrar as evidências em `docs/TESTES_REFATORACAO.md`.
- **Fase 3 — Evolução incremental das demais camadas:** aplicar de forma progressiva a separação entre JSP, controllers, serviços e DAOs com `ConnectionProvider`, verificando a execução no Open Liberty e a estabilidade funcional.

## 5. Riscos, mitigação e critérios de aceite

- **Risco de regressão funcional ou de ambiente:** alterações em conexões,## 5. Riscos, mitigação e critérios de aceite

- **Risco de regressão funcional ou de ambiente:** alterações em conexões, regras de negócio, rotas/JSPs ou formatação de datas podem quebrar fluxos legados ou a inicialização no Open Liberty. Mitigação: avançar em etapas pequenas, preservar assinaturas e contratos compatíveis durante a transição, validar com `.\gradlew.bat build` e revisar as mudanças antes do merge na `main`.
- **Risco de conflito entre branches:** como cada frente atua em camadas específicas (`util`, serviços, persistência/DAO, camada web MVC e testes), alterações sobrepostas ou fora do escopo podem gerar conflitos. Mitigação: manter o escopo delimitado por camada, atualizar a branch com a base mais recente e alinhar a ordem de integração.
- **Critérios de aceite da Função 1:** documentação arquitetural (`DIAGNOSTICO_ARQUITETURA.md`, `DIAGRAMA_AS_IS.md`, `DIAGRAMA_TO_BE.md` e `PLANO_MODERNIZACAO.md`) consistente e com blocos válidos, `DateTimeUtils` refatorado sem regressão de build (`.\gradlew.bat build` com `BUILD SUCCESSFUL`) e PR aberto e revisado para integração na `main`.
