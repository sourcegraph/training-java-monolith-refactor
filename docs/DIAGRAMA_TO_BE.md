# Diagrama da arquitetura proposta (TO-BE)

A arquitetura proposta organiza o Big Bad Monolith de forma incremental, preservando Java, Apache Derby e Open Liberty e separando apresentação, controle de requisições, regras de negócio, persistência e utilitários.

```mermaid
flowchart TD
    Browser[Navegador Web] -->|HTTP / Form e Navegacao| Controller[Camada de Controle: Servlets / Controllers]
    Controller -->|Delega regras e consultas| Service[Camada de Servico: BillingService e Servicos de Dominio]
    Controller -->|Encaminha dados preparados| JSP[Camada de Apresentacao: JSP como View]

    Listener[StartupListener @WebListener] -->|Coordena inicializacao| InitService[DataInitializationService]
    InitService -->|Popula dados iniciais via| DAO[Camada DAO: UserDAO, CustomerDAO, BillingCategoryDAO, BillableHourDAO]

    Service -->|Usa DAOs| DAO
    Service -->|Usa metodos de data/hora| Util[Pacote Util Refatorado: DateTimeUtils]

    DAO -->|Obtem conexao via| ConnProvider[Acesso a Conexoes: ConnectionProvider / DataSource]
    Listener -.->|Coordena encerramento dos recursos| ConnProvider
    ConnProvider -->|JDBC / SQL| Derby[(Apache Derby)]

    Service -.->|Opera sobre| Entity[Camada Entity: User, Customer, BillingCategory, BillableHour]
    DAO -.->|Mapeia e persiste| Entity
```
