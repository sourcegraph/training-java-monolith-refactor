# Diagnóstico de Arquitetura — Big Bad Monolith

## 1. Registro da execução original (Baseline)

**Data:** 28/11/2026

**Servidor:** Open Liberty

**Comando utilizado:** `.\gradlew.bat libertyDev`

**Endereço:** http://localhost:9080/big-bad-monolith/

**Resultado:** Execução bem-sucedida.

### Evidências observadas

- Dashboard carregado corretamente.
- Indicadores Total Customers, Total Users e Total Revenue exibidos.
- Banco de dados inicializado com sucesso.
- Aplicação implantada no Open Liberty.

**Conclusão:** A versão original do sistema foi executada com sucesso, estabelecendo uma referência inicial (*baseline*) para a análise arquitetural e posterior refatoração.



## 2. Análise preliminar do utilitário DateTimeUtils

**Arquivo analisado:** `DateTimeUtils.java`

**Pacote:** `com.sourcegraph.demo.bigbadmonolith.util`

### Responsabilidade

A classe centraliza operações auxiliares relacionadas a datas e horários, incluindo formatação, conversão entre tipos de data e identificação de dias úteis.

### Problemas identificados

- Formatação manual de datas e horários, aumentando a complexidade do código.
- Tratamento inconsistente de valores nulos.
- Captura genérica de exceções e impressão de erros diretamente no console.
- Uso de `synchronized` para controlar o acesso ao `SimpleDateFormat` compartilhado.
- Declaração de um formatador que não é utilizado.
- Dependência da biblioteca Joda-Time.

### Oportunidades de melhoria

- Simplificar os métodos de formatação.
- Padronizar o tratamento de valores nulos e exceções.
- Remover declarações e importações desnecessárias.
- Avaliar a utilização da API moderna `java.time`.
- Melhorar a legibilidade e a manutenibilidade da classe.

**Conclusão preliminar:** A classe DateTimeUtils apresenta oportunidades de melhoria e foi identificada como uma possível candidata à refatoração. A decisão final deverá considerar seus locais de utilização e a compatibilidade com o restante do sistema.



### Dependências identificadas

A classe `DateTimeUtils` possui dependência direta com `BillingService`.

Foram identificadas duas chamadas:

- `getCurrentDateAndLog()`: utilizada para registrar a data de geração da cobrança.
- `isWorkingDay()`: utilizada para verificar se a data de lançamento corresponde a um dia útil.

Os demais métodos não apresentaram referências dentro de `src/main`.

**Observação:** será necessário preservar o comportamento das funcionalidades dependentes durante a refatoração.



### Análise de impacto no BillingService

Foi identificado que o BillingService utiliza dois métodos da classe DateTimeUtils:

- `getCurrentDateAndLog()`: fornece a data de geração da cobrança.
- `isWorkingDay()`: identifica registros realizados em finais de semana durante a validação de horas.

### Comportamentos que devem ser preservados

- Retorno da data atual na geração de cobranças.
- Identificação correta de dias úteis.
- Emissão de aviso para registros realizados aos finais de semana.

### Oportunidade adicional de melhoria

O método `getCurrentDateAndLog()` apresenta uma responsabilidade adicional ao imprimir mensagens diretamente no console. Esse comportamento deverá ser avaliado durante a refatoração.

**Conclusão:** A refatoração de DateTimeUtils deverá preservar sua integração com BillingService e não modificar as regras de negócio existentes.



### Estrutura de testes

Durante a análise da estrutura do projeto, foi verificado que o diretório `src/test` não existe.

**Impacto identificado:** não foi encontrada uma estrutura convencional de testes automatizados no projeto. Isso representa uma possível limitação para validar alterações e preservar o comportamento do sistema durante a modernização.

**Observação:** a ausência do diretório não comprova, isoladamente, que não existam testes em outros locais.



### Verificação da execução dos testes

**Comando:** `.\gradlew.bat test`

**Resultado:** BUILD SUCCESSFUL.

**Análise:** A tarefa de testes do Gradle foi concluída sem falhas. Entretanto, como não foi encontrado o diretório `src/test`, não foram identificados testes automatizados do projeto para execução.

**Observação adicional:** O Gradle apresentou avisos sobre funcionalidades obsoletas que poderão ser incompatíveis com a versão 9.0. Esses avisos devem ser investigados separadamente.



### Análise de dependências — DateTimeUtils

Foram identificados oito métodos na classe `DateTimeUtils`.

A pesquisa de referências em `src/main` encontrou duas chamadas externas, ambas na classe `BillingService`:

- `getCurrentDateAndLog()`: utilizado na geração de cobranças, para registrar a data de geração.
- `isWorkingDay()`: utilizado na validação de horas lançadas, para identificar finais de semana.

O método `formatForDisplay()` utiliza internamente `convertToJavaUtilDate()`.

Os demais métodos não apresentaram chamadas externas na pesquisa realizada.

**Conclusão:** a refatoração deve preservar as funcionalidades utilizadas por `BillingService` e avaliar os demais métodos antes de qualquer alteração ou remoção.



### Inventário do pacote util

Durante a análise do pacote `com.sourcegraph.demo.bigbadmonolith.util`, foi identificada apenas uma classe:

- `DateTimeUtils.java`

**Conclusão:** o pacote utilitário possui baixa quantidade de classes, concentrando suas operações auxiliares de data e hora em uma única classe. Essa concentração será considerada na proposta de refatoração.



### Análise preliminar da camada de apresentação

Foram identificadas seis páginas JSP no diretório `src/main/webapp`:

- `index.jsp`
- `customers.jsp`
- `users.jsp`
- `categories.jsp`
- `hours.jsp`
- `reports.jsp`

Também foi identificado o arquivo `WEB-INF/web.xml`, relacionado à configuração da aplicação web.

**Conclusão preliminar:** o sistema utiliza JSP na camada de apresentação. Será necessário analisar a comunicação entre essas páginas e as demais camadas para compreender melhor o acoplamento arquitetural.



### Configuração da aplicação web

O arquivo `WEB-INF/web.xml` apresenta as seguintes configurações:

- Nome da aplicação: Big Bad Monolith.
- Versão declarada: Jakarta Servlet 5.0.
- Página inicial: `index.jsp`.

Não foram encontradas declarações explícitas de servlets, filtros ou listeners no arquivo.

**Observação:** existe uma classe `StartupListener.java` no código-fonte. Seu mecanismo de registro deverá ser investigado separadamente.



### Análise do componente StartupListener

A classe `StartupListener` implementa `ServletContextListener` e utiliza `@WebListener` para executar operações durante o ciclo de vida da aplicação.

Na inicialização:
- Verifica a disponibilidade de um DataSource gerenciado pelo Open Liberty.
- Inicializa o esquema do banco quando necessário.
- Executa a inicialização de dados de exemplo por meio de `DataInitializationService`.

No encerramento:
- Verifica o modo de execução.
- Encerra o Derby embarcado quando utilizado.
- Delega ao servidor o gerenciamento do DataSource quando executada no Liberty.

**Ponto de atenção arquitetural:** a classe possui dependências diretas de componentes DAO e Service e concentra decisões relacionadas ao ciclo de vida do banco de dados.

**Observação:** esta classe será analisada no diagnóstico, mas não faz parte do escopo de refatoração de código da Função 1.



### Análise da página index.jsp

A página inicial executa diretamente operações de acesso a dados e processamento de informações.

Foram identificados os seguintes problemas:

- Instanciação direta de quatro classes DAO.
- Consulta de clientes, usuários, horas faturáveis e categorias diretamente na JSP.
- Cálculo do faturamento total dentro da camada de apresentação.
- Tratamento de exceções de banco de dados na própria página.
- Mistura de HTML, CSS, Java e lógica de negócio.

**Problema arquitetural:** forte acoplamento entre a camada de apresentação e a camada de persistência, com concentração de responsabilidades na página JSP.

**Impacto:** dificulta manutenção, testes automatizados, reutilização da lógica e evolução independente da interface.

**Recomendação:** separar o processamento e o acesso a dados da apresentação, centralizando essas responsabilidades em componentes apropriados da arquitetura modernizada.



### Análise da página customers.jsp

A página de gerenciamento de clientes concentra responsabilidades de apresentação, processamento e persistência.

Problemas identificados:

- Instanciação direta de `CustomerDAO`.
- Cadastro e exclusão de clientes executados diretamente na JSP.
- Interpretação dos parâmetros HTTP e controle de ações na camada de apresentação.
- Ordenação dos clientes dentro da página.
- Tratamento de exceções e exibição de erros diretamente na interface.
- Exclusão de registros por meio de requisição GET.

**Problema arquitetural:** mistura de responsabilidades e forte acoplamento entre apresentação e persistência.

**Risco adicional:** operações que modificam dados são acionadas por GET, contrariando a semântica esperada desse método HTTP.

**Recomendação:** transferir o processamento das requisições para componentes controladores e manter a JSP responsável pela apresentação.



### Análise da página users.jsp

A página de gerenciamento de usuários apresenta forte acoplamento entre apresentação e persistência.

Problemas identificados:

- Instanciação direta de `UserDAO`, `BillableHourDAO` e `BillingCategoryDAO`.
- Cadastro de usuários diretamente na JSP.
- Consultas de usuários, horas faturáveis e categorias na camada de apresentação.
- Cálculo do total de horas e faturamento individual de cada usuário dentro da página.
- Relacionamento entre usuários, horas e categorias realizado por meio de estruturas e laços na JSP.
- Tratamento de exceções diretamente na interface.

**Problema arquitetural:** concentração de responsabilidades de acesso a dados e processamento de informações na camada de apresentação.

**Impacto:** dificulta manutenção, reutilização, testes e evolução independente da interface.

**Recomendação:** transferir consultas e cálculos para componentes de serviço, deixando a JSP responsável pela exibição dos resultados.



### Análise da página categories.jsp

A página de gerenciamento de categorias apresenta mistura de responsabilidades entre apresentação, processamento e persistência.

Problemas identificados:

- Instanciação direta de `BillingCategoryDAO` e `BillableHourDAO`.
- Cadastro e atualização de categorias diretamente na JSP.
- Conversão e validação de parâmetros HTTP na camada de apresentação.
- Cálculo do total de horas e faturamento por categoria dentro da página.
- Ordenação dos registros na JSP.
- Tratamento de exceções diretamente na interface.

**Problema arquitetural:** forte acoplamento entre apresentação e persistência, com concentração de regras de processamento e cálculos financeiros na camada de apresentação.

**Recomendação:** centralizar operações e cálculos em componentes de serviço, mantendo a JSP responsável pela apresentação.



### Análise da página hours.jsp

A página de registro de horas concentra responsabilidades de apresentação, processamento, validação e persistência.

Problemas identificados:

- Instanciação direta de quatro classes DAO.
- Cadastro de horas diretamente na JSP.
- Conversão e validação de parâmetros HTTP na camada de apresentação.
- Consultas de múltiplas entidades diretamente na página.
- Construção de mapas para relacionar clientes, usuários e categorias.
- Ordenação e limitação dos registros aos 20 mais recentes na JSP.
- Cálculo do valor financeiro de cada lançamento na apresentação.
- Tratamento de exceções diretamente na interface.

**Problema arquitetural:** forte acoplamento entre apresentação, processamento e persistência, com concentração excessiva de responsabilidades.

**Impacto:** dificulta manutenção, testes, reutilização de regras e evolução independente das funcionalidades.

**Recomendação:** transferir validações e processamento para componentes apropriados, centralizar consultas e cálculos na camada de serviço e manter a JSP dedicada à apresentação.



### Análise da página reports.jsp

A página de relatórios concentra responsabilidades de apresentação, acesso a dados, processamento de requisições e cálculos financeiros.

**Problemas identificados:**
- Instanciação direta de quatro classes DAO.
- Criação de conexões JDBC diretamente na JSP.
- Execução de consultas SQL dentro da camada de apresentação.
- Processamento de parâmetros HTTP diretamente na página.
- Cálculos de horas trabalhadas, receitas, valores médios e totais na JSP.
- Formatação de valores monetários misturada à lógica de geração dos relatórios.
- Tratamento de exceções diretamente na interface.
- Uso de `double` para cálculos financeiros, sujeito a imprecisões.

**Impactos arquiteturais:**

A página apresenta forte acoplamento entre apresentação e persistência, além de concentrar regras de processamento que deveriam estar em uma camada de serviço. Essa estrutura dificulta a manutenção, a reutilização da lógica e a realização de testes isolados.

**Direcionamento para modernização:**

Centralizar consultas e cálculos dos relatórios na camada de serviço, utilizar os DAOs como responsáveis pelo acesso aos dados e manter nas páginas JSP apenas a apresentação das informações recebidas.



### Análise da classe BillingService

A classe BillingService concentra funcionalidades relacionadas à geração de cobranças, relatórios mensais e validação de lançamentos de horas.

**Responsabilidades identificadas:**
- Geração de cobranças individuais por cliente.
- Cálculo de valores e total de horas trabalhadas.
- Geração de relatórios mensais de receitas.
- Agrupamento de receitas por categoria.
- Validação de clientes, categorias, horas e datas.

**Problemas identificados:**
- Instanciação direta de três classes DAO, gerando acoplamento entre serviço e persistência.
- Consultas individuais de categorias dentro de laços de repetição, podendo causar excesso de acessos ao banco.
- Retorno de relatórios utilizando Map<String, Object>, dificultando a identificação e o controle dos dados.
- Tratamento inconsistente de exceções e erros de validação.
- Concentração de consultas, cálculos financeiros, validações e montagem de relatórios na mesma classe.

**Impactos arquiteturais:**

Apesar de existir uma camada de serviços, sua implementação apresenta acoplamento direto com a persistência e dificuldades de testabilidade e manutenção. A consulta de categorias dentro de laços também pode comprometer o desempenho em conjuntos maiores de dados.

**Direcionamento para modernização:**

Melhorar a organização das dependências, reduzir consultas repetitivas ao banco, padronizar o tratamento de erros e utilizar estruturas de retorno tipadas para representar cobranças e relatórios.



### Análise da classe DatabaseService

A classe DatabaseService funciona como uma camada intermediária entre a aplicação e o UserDAO, disponibilizando operações de gerenciamento de usuários.

**Responsabilidades identificadas:**
- Cadastro e atualização de usuários.
- Busca de usuários por ID e e-mail.
- Listagem de usuários.
- Exclusão de usuários.
- Encerramento das conexões com o banco de dados.

**Problemas identificados:**
- Instanciação direta de UserDAO, gerando acoplamento entre serviço e persistência.
- Métodos que apenas delegam operações ao DAO, sem acrescentar regras de negócio ou processamento.
- Mistura de operações de gerenciamento de usuários com o encerramento global do banco de dados.
- Ausência de tratamento explícito de exceções na classe.

**Impactos arquiteturais:**

A classe apresenta pouca lógica de serviço própria, funcionando principalmente como uma camada de encaminhamento de operações. Além disso, mistura responsabilidades distintas, dificultando a organização e a manutenção da aplicação.

**Direcionamento para modernização:**

Reavaliar a necessidade dessa camada intermediária, organizar o gerenciamento do ciclo de vida das conexões em uma responsabilidade apropriada e reduzir o acoplamento entre serviço e persistência.



### Análise da classe DataInitializationService

A classe DataInitializationService é responsável pela criação e inserção de dados de demonstração durante a inicialização da aplicação.

**Responsabilidades identificadas:**
- Verificação da existência de usuários cadastrados.
- Criação de usuários, clientes e categorias de cobrança.
- Registro de lançamentos de horas de demonstração.
- Persistência dos dados por meio das classes DAO.

**Problemas identificados:**
- Instanciação direta de quatro classes DAO, gerando acoplamento.
- Verificação da inicialização baseada exclusivamente na existência de usuários.
- Ausência de controle transacional explícito para garantir a consistência da criação dos dados.
- Concentração da definição e persistência dos dados de demonstração na mesma classe.

**Impactos arquiteturais:**

A inicialização pode ser interrompida prematuramente caso existam usuários, mas outros dados necessários estejam ausentes. Além disso, falhas durante a execução podem deixar o banco parcialmente inicializado.

**Direcionamento para modernização:**

Melhorar o controle de integridade da inicialização, avaliar o uso de transações e reduzir o acoplamento entre o serviço e as classes de persistência.



### Análise da classe ConnectionManager

A classe ConnectionManager é responsável pelo gerenciamento das conexões JDBC com o banco Apache Derby e pela inicialização da estrutura do banco de dados.

**Responsabilidades identificadas:**
- Carregamento do driver JDBC do Derby.
- Abertura de conexões com o banco de dados.
- Criação das tabelas users, customers, billing_categories e billable_hours.
- Verificação da existência de tabelas durante a inicialização.
- Encerramento do banco de dados.

**Problemas identificados:**
- Concentração do gerenciamento de conexões e da criação do schema na mesma classe.
- Dependência direta do Apache Derby.
- Configurações de conexão, usuário e senha definidas diretamente no código.
- Inicialização automática do banco por meio de bloco estático.
- Tratamento genérico de exceções durante o encerramento.
- Dependência de um SQLState específico para identificar tabelas existentes.

**Impactos arquiteturais:**

A classe apresenta forte acoplamento com a tecnologia de banco de dados utilizada e concentra responsabilidades distintas. A inicialização automática também reduz o controle sobre o ciclo de vida da persistência.

**Direcionamento para modernização:**

Separar o gerenciamento de conexões da inicialização do schema, externalizar as configurações de conexão e melhorar o tratamento de exceções, mantendo compatibilidade com o ambiente Open Liberty e o Derby.



### Análise dos gerenciadores de conexão

O sistema possui duas classes responsáveis pelo gerenciamento de conexões com o banco de dados:

- `ConnectionManager`: utiliza diretamente o driver JDBC do Apache Derby em modo embutido.
- `LibertyConnectionManager`: tenta obter um `DataSource` gerenciado pelo Open Liberty através de JNDI (`jdbc/DefaultDataSource`), utilizando o `ConnectionManager` como alternativa caso a configuração não esteja disponível.

**Problemas arquiteturais identificados:**

- Responsabilidades de conexão e inicialização do esquema do banco estão concentradas nos gerenciadores.
- Existe duplicação das instruções SQL de criação das quatro tabelas nas duas classes.
- `LibertyConnectionManager` possui dependência direta de `ConnectionManager`, acoplando as duas estratégias de conexão.
- A inicialização estática dificulta o controle do ciclo de vida e da configuração das conexões.
- O tratamento de exceções pode ocultar problemas de configuração ao recorrer automaticamente ao banco embutido.
- Ambas as classes utilizam o SQLState `X0Y32` para ignorar erros de criação de tabelas existentes, com tratamento semelhante.

**Conclusão:** A arquitetura apresenta acoplamento entre infraestrutura de banco de dados e inicialização do esquema, além de duplicação de código. Uma evolução possível seria separar o gerenciamento de conexões da responsabilidade de criação e manutenção do esquema do banco.



### Análise do DAO de usuários

A classe `UserDAO` implementa as operações de persistência da entidade User na tabela users, oferecendo métodos para cadastro, consulta por ID, consulta por e-mail, listagem, atualização e exclusão.

**Aspectos positivos:**
- Utilização de PreparedStatement nas consultas e operações SQL.
- Gerenciamento automático dos recursos JDBC por try-with-resources.
- Separação das operações de persistência em uma classe DAO específica.

**Problemas identificados:**
- Dependência direta de LibertyConnectionManager.
- Repetição de estruturas de conexão e tratamento de resultados.
- Conversão genérica de exceções SQL em RuntimeException.
- Ausência de validações explícitas dos dados recebidos.

**Conclusão:** A classe apresenta uma separação básica entre persistência e demais responsabilidades, mas ainda possui acoplamento com o gerenciamento de conexões e oportunidades de melhoria na reutilização de código e no tratamento de exceções.



### Análise do DAO de clientes

A classe `CustomerDAO` implementa as operações de persistência da entidade Customer na tabela customers, incluindo cadastro, consulta por ID, listagem, atualização e exclusão.

**Aspectos positivos:**
- Possui validações básicas para os dados de clientes.
- Utiliza PreparedStatement nas operações parametrizadas.
- Gerencia automaticamente os recursos JDBC por try-with-resources.
- Centraliza a conversão dos resultados SQL em objetos Customer por meio do método mapRowToCustomer().

**Problemas identificados:**
- Dependência direta de LibertyConnectionManager.
- Uso de SELECT * nas consultas.
- Repetição de validações entre os métodos de cadastro e atualização.
- Tratamento de exceções inconsistente em relação ao UserDAO.
- Ausência de padronização na conversão dos resultados SQL entre os DAOs.

**Conclusão:** Embora apresente boas práticas de validação e organização do mapeamento de dados, a classe demonstra inconsistências em relação ao padrão adotado por outros DAOs, indicando a necessidade de maior padronização na camada de persistência.



### Análise do DAO de categorias de cobrança

A classe `BillingCategoryDAO` implementa as operações de persistência da entidade BillingCategory na tabela billing_categories, incluindo cadastro, consulta por ID, listagem, atualização e exclusão.

**Aspectos positivos:**
- Utilização de PreparedStatement nas operações parametrizadas.
- Gerenciamento automático dos recursos JDBC por try-with-resources.
- Utilização de BigDecimal para representar valores monetários.
- Centralização do mapeamento dos resultados SQL por meio do método mapRowToCategory().

**Problemas identificados:**
- Dependência direta de LibertyConnectionManager.
- Uso de SELECT * nas consultas.
- Validação insuficiente dos dados recebidos nos métodos de cadastro e atualização.
- Ausência de padronização no tratamento de exceções em relação ao UserDAO.

**Conclusão:** A classe apresenta uma estrutura organizada para operações de persistência, mas possui lacunas de validação e inconsistências em relação aos demais DAOs, reforçando a necessidade de padronização da camada de acesso a dados.



### Análise do DAO de registros de horas

A classe `BillableHourDAO` implementa as operações de persistência da entidade BillableHour na tabela billable_hours, incluindo cadastro, consulta por ID, consultas por cliente e usuário, listagem, atualização e exclusão.

**Aspectos positivos:**
- Utilização de PreparedStatement nas consultas parametrizadas.
- Gerenciamento automático dos recursos JDBC por try-with-resources.
- Utilização de BigDecimal para representar a quantidade de horas.
- Centralização do mapeamento dos resultados SQL por meio do método mapRowToBillableHour().
- Disponibilização de consultas específicas por cliente e usuário.

**Problemas identificados:**
- Dependência direta de LibertyConnectionManager.
- Uso de SELECT * nas consultas.
- Ausência de validações explícitas dos dados recebidos.
- Possibilidade de erros quando a data do registro é nula.
- Ausência de verificação do resultado e da chave gerada no cadastro.
- Repetição de estruturas de conexão e execução SQL.
- Tratamento de exceções inconsistente em relação ao UserDAO.

**Conclusão:** A classe concentra adequadamente as operações de persistência dos registros de horas, mas apresenta oportunidades de melhoria na validação, no tratamento de exceções e na reutilização de código. Por ser responsável por uma entidade relacionada a clientes, usuários e categorias, possui papel importante na camada de persistência do sistema.



### Análise da entidade BillableHour

A classe BillableHour representa os registros de horas trabalhadas no sistema, contendo identificadores de cliente, usuário e categoria de cobrança, além da quantidade de horas, observação, data do registro e data de criação.

**Aspectos positivos:**
- Utilização de atributos privados.
- Disponibilização de construtores e métodos getters e setters.
- Utilização de BigDecimal para representar a quantidade de horas.
- Utilização de Joda-Time para representação temporal.

**Problemas identificados:**
- Ausência de validações explícitas nos construtores e setters.
- Representação dos relacionamentos por identificadores, sem referências diretas às entidades relacionadas.
- Mutabilidade de todos os atributos, permitindo alterações sem validação de consistência.

**Conclusão:** A entidade possui uma estrutura simples de representação de dados, com encapsulamento básico, mas não incorpora regras de validação ou consistência próprias, deixando essas responsabilidades para outras partes da aplicação.



### Análise da entidade BillingCategory

A classe BillingCategory representa uma categoria de cobrança, contendo identificador, nome, descrição e valor por hora.

**Aspectos positivos:**
- Utilização de atributos privados.
- Utilização de BigDecimal para representação do valor monetário.
- Disponibilização de diferentes construtores.
- Encapsulamento por meio de getters e setters.

**Problemas identificados:**
- Ausência de validações explícitas nos construtores e setters.
- Possibilidade de atribuição de valores monetários inválidos, como valores negativos.
- Mutabilidade de todos os atributos.
- Ausência de regras de domínio próprias para garantir a consistência dos dados.

**Conclusão:** A entidade possui uma estrutura básica de representação de dados, mas não incorpora regras de validação ou consistência, delegando essas responsabilidades a outras camadas do sistema.



### Análise da entidade Customer

A classe Customer representa um cliente cadastrado no sistema, armazenando identificador, nome, e-mail, endereço e data de criação.

**Aspectos positivos:**
- Utilização de atributos privados.
- Disponibilização de diferentes construtores.
- Encapsulamento por meio de getters e setters.
- Inicialização automática da data de criação no construtor destinado à criação de novos clientes.

**Problemas identificados:**
- Ausência de validações explícitas nos construtores e setters.
- Mutabilidade de todos os atributos.
- Dependência direta do relógio do sistema para inicialização da data de criação.

**Conclusão:** A entidade possui uma estrutura simples e adequada à representação de dados, mas não incorpora mecanismos próprios de validação e consistência, além de apresentar dependência direta do relógio do sistema para registrar sua criação.



### Análise da entidade User

A classe User representa um usuário do sistema, armazenando identificador, e-mail e nome.

**Aspectos positivos:**
- Utilização de atributos privados.
- Disponibilização de diferentes construtores.
- Encapsulamento por meio de getters e setters.
- Estrutura simples, sem dependências externas.

**Problemas identificados:**
- Ausência de validações explícitas nos construtores e setters.
- Mutabilidade de todos os atributos.
- Ausência de regras de domínio próprias para garantir a consistência dos dados.

**Conclusão:** A entidade apresenta uma estrutura simples de representação de dados, com encapsulamento básico, mas não possui mecanismos internos de validação ou controle de consistência.



## Consolidação da arquitetura geral do sistema

A análise consolidada da arquitetura geral reúne os achados da engenharia reversa nas camadas do Big Bad Monolith (apresentação em JSP, serviços de negócio/dados, persistência via DAO/JDBC com Apache Derby e Open Liberty, entidades de domínio e utilitário de datas), evidenciando concentração de responsabilidades e ausência de separação clara entre camadas.

**Responsabilidades identificadas:**
- Apresentação e interação web por meio das páginas JSP (index.jsp, customers.jsp, users.jsp, categories.jsp, hours.jsp e reports.jsp) executadas no Open Liberty.
- Regras de negócio, cálculos financeiros, validações e inicialização/encerramento de dados/conexões distribuídos entre BillingService, DatabaseService e DataInitializationService.
- Acesso a dados, gerenciamento de conexões e criação de schema por meio de ConnectionManager, LibertyConnectionManager, UserDAO, CustomerDAO, BillingCategoryDAO e BillableHourDAO.
- Representação de entidades de domínio (BillableHour, BillingCategory, Customer e User) e formatação/conversão de datas em DateTimeUtils.

**Problemas identificados:**
- Acoplamento: forte acoplamento entre camadas, com páginas JSP instanciando DAOs diretamente, abrindo conexões JDBC e executando regras e cálculos; serviços instanciando DAOs diretamente e dependendo de utilitários com efeitos colaterais; DAOs acoplados estaticamente a LibertyConnectionManager.getConnection(); e StartupListener misturando ciclo de vida web com inicialização/encerramento de banco.
- Duplicação: repetição da definição DDL das tabelas e da verificação do SQLState X0Y32 entre ConnectionManager e LibertyConnectionManager; repetição de padrões de acesso JDBC, mapeamento de linhas e uso de SELECT * entre DAOs; e duplicação de regras de cálculo, validação e consulta entre JSPs e serviços.
- Complexidade: métodos longos e com múltiplas responsabilidades em JSPs, serviços e gerenciadores de conexão, além de consultas individuais dentro de laços, lógica condicional espalhada, uso de Map<String, Object> para retorno estruturado e uso de double em cálculos financeiros em reports.jsp.
- Documentação: ausência de testes automatizados na base original (pasta src/test inexistente) e necessidade de consolidar a ficha técnica, o diagnóstico e os diagramas arquiteturais em documentação estruturada do projeto.
- Manutenibilidade: inconsistência no tratamento de exceções (SQLException propagada em alguns DAOs, convertida em RuntimeException em outros, capturada genericamente ou suprimida em encerramentos/inicializações), validações misturadas entre camadas, ausência de controle transacional explícito e falta de encapsulamento de invariantes nas entidades.

**Impactos arquiteturais:**
A mistura de apresentação, persistência, regras de negócio e infraestrutura reduz a modularidade, dificulta a evolução incremental e a testabilidade isolada dos componentes, eleva o risco de regressões e torna a manutenção mais custosa.

**Direcionamento para modernização:**
Preservar a stack base (Java, Apache Derby e Open Liberty) e o comportamento original enquanto se avança de forma incremental para uma separação mais nítida entre apresentação, controle, serviços e persistência, consolidando os diagramas AS-IS e TO-BE, o plano de modernização e a refatoração restrita ao pacote util no escopo da Função 1.