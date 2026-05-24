# Gestão de Vagas

API backend para gerenciamento de vagas e candidaturas. Esta aplicação provê endpoints para cadastro e autenticação de empresas e candidatos, criação e listagem de vagas, inscrição de candidatos em vagas e endpoints protegidos por JWT. Foi desenvolvida como projeto de portfólio para demonstrar boas práticas com Spring Boot, segurança baseada em JWT e integração com observability (Prometheus + Actuator).

**Tecnologias e Padrões (Tech Stack)**

- **Linguagem:** Java 17 (configurado em `pom.xml`) — arquivo: [pom.xml](pom.xml#L1)
- **Framework:** Spring Boot 3 (starter parent definido em `pom.xml`) — arquivo: [pom.xml](pom.xml#L1)
- **Persistência:** Spring Data JPA + PostgreSQL (conexão configurável via `application.properties`) — arquivo: [src/main/resources/application.properties](src/main/resources/application.properties#L1)
- **Autenticação:** JWT com `java-jwt` e filtros customizados (`SecurityCandidateFilter`, `SecurityCompanyFilter`) — arquivos: [SecurityConfig.java](src/main/java/br/com/gabrielmartins/gestao_vagas/security/SecurityConfig.java#L1), [JWTProvider.java](src/main/java/br/com/gabrielmartins/gestao_vagas/providers/JWTProvider.java#L1)
- **Documentação:** OpenAPI/Swagger via `springdoc-openapi` — arquivo: [SwaggerConfig.java](src/main/java/br/com/gabrielmartins/gestao_vagas/config/SwaggerConfig.java#L1)
- **Observability:** Spring Boot Actuator + Micrometer Prometheus (configurado em `pom.xml` e `application.properties`) — arquivos: [pom.xml](pom.xml#L1), [src/main/resources/application.properties](src/main/resources/application.properties#L1)
- **Testes:** JUnit e H2 para testes de integração (configuração de teste em `application-test.properties`) — arquivo: [src/main/resources/application-test.properties](src/main/resources/application-test.properties#L1)
- **Empacotamento/Build:** Maven (wrapper incluído `mvnw`)

**Arquitetura e Decisões de Design**

- **Organização por módulos:** código organizado em módulos por domínio (`modules/candidate`, `modules/company`) seguindo separação de responsabilidades entre controllers, useCases e repositories.
- **Camadas:** fluxo típico: Controller → UseCase (serviço) → Repository → Banco de dados. Diagrama simples abaixo.

```mermaid
flowchart LR
  Client -->|HTTP| Controllers
  Controllers --> UseCases
  UseCases --> Repositories
  Repositories -->|JPA| Database[(PostgreSQL / H2)]
  UseCases -->|metrics| Actuator[Actuator / Micrometer]
  Client -->|OpenAPI| Swagger[Swagger UI]
```

- **Segurança / Escalabilidade:** a aplicação usa tokens JWT (providers em `providers`) e filtros Spring Security para autenticação/autorizações baseadas em roles (`CANDIDATE`, `COMPANY`), o que torna o serviço stateless e fácil de escalar horizontalmente. Arquivo: [SecurityConfig.java](src/main/java/br/com/gabrielmartins/gestao_vagas/security/SecurityConfig.java#L1)
- **Concorrência e race conditions:** como padrão, o projeto delega consistência para o banco (transações JPA) e modelagem de domínio (constraints e chaves únicas). Para cenários com alta concorrência recomenda-se uso de estratégias adicionais: bloqueio otimista (versionamento), transações com isolamento adequado e/ou filas/locks no nível do banco.
- **Mensageria:** não há filas assíncronas implementadas neste projeto. Caso seja necessário, sugerimos introduzir uma arquitetura de filas (RabbitMQ/Kafka) com workers para processos pesados (ex.: envio de e-mails, processamento de candidaturas em massa).

**Pré-requisitos e Configuração Local**

- **Java:** 17 — ver propriedade `java.version` em [pom.xml](pom.xml#L1)
- **Maven:** `mvn` ou use o wrapper `./mvnw` incluído
- **Docker (opcional):** para levantar PostgreSQL e Prometheus via `docker-compose` — arquivo: [docker-compose.yaml](docker-compose.yaml#L1)

Exemplo de variáveis de ambiente (pode criar um `.env` ou exportar no terminal):

- `DB_URL` (ex.: `jdbc:postgresql://localhost:5432/gestao_vagas`)
- `DB_USER` (ex.: `postgres`)
- `DB_PASSWORD` (ex.: `password`)
- `DB_NAME` (opcional, usado no docker-compose)
- `JWT_SECRET` e `JWT_SECRET_CANDIDATE` (chaves HMAC para assinatura/validação JWT)
- `SONAR_TOKEN` (opcional)

Comandos de exemplo para rodar localmente:

```bash
# levantar postgres e prometheus (opcional)
docker-compose up -d

# rodar a aplicação com o wrapper Maven
./mvnw spring-boot:run

# ou empacotar e executar o jar
./mvnw clean package
java -jar target/*.jar

# rodar testes
./mvnw test
```

**Documentação da API**

- **Swagger UI (OpenAPI):** disponível em `/swagger-ui/index.html` quando a aplicação estiver rodando (configurada via `springdoc-openapi`). Ver: [SwaggerConfig.java](src/main/java/br/com/gabrielmartins/gestao_vagas/config/SwaggerConfig.java#L1)

- **Rotas principais e exemplos:**

- **Autenticação de empresa**: `POST /company/auth`
  - Request JSON exemplo:
    ```json
    { "email": "empresa@exemplo.com", "password": "senha" }
    ```
  - Resposta de sucesso (exemplo):
    ```json
    { "token": "Bearer eyJhbGciOiJI..." }
    ```
  - Arquivo controlador: [AuthCompanyController.java](src/main/java/br/com/gabrielmartins/gestao_vagas/modules/company/controllers/AuthCompanyController.java#L1)

- **Cadastro de empresa**: `POST /company/` (public)
  - Body: `CompanyEntity` conforme DTO/entidade do módulo `company` — controlador: [CompanyController.java](src/main/java/br/com/gabrielmartins/gestao_vagas/modules/company/controllers/CompanyController.java#L1)

- **Autenticação de candidato**: `POST /candidate/auth`
  - Request JSON exemplo:
    ```json
    { "email": "candidato@exemplo.com", "password": "senha" }
    ```
  - Arquivo controlador: [AuthCandidateController.java](src/main/java/br/com/gabrielmartins/gestao_vagas/modules/candidate/controllers/AuthCandidateController.java#L1)

- **Cadastro de candidato**: `POST /candidate/` (public)
  - Body: `CandidateEntity` — controlador: [CandidateController.java](src/main/java/br/com/gabrielmartins/gestao_vagas/modules/candidate/controllers/CandidateController.java#L1)

- **Perfil do candidato (protegido)**: `GET /candidate/` — requer `Authorization: Bearer <token>` com role `CANDIDATE`.

- **Cadastro de vaga (protegido)**: `POST /company/jobs/` — requer `Authorization: Bearer <token>` com role `COMPANY`.

Exemplo de `curl` para endpoint protegido:

```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/candidate/
```

**Referências de código úteis**

- Principal: [GestaoVagasApplication.java](src/main/java/br/com/gabrielmartins/gestao_vagas/GestaoVagasApplication.java#L1)
- Configurações de segurança: [SecurityConfig.java](src/main/java/br/com/gabrielmartins/gestao_vagas/security/SecurityConfig.java#L1)
- Provedores JWT: [JWTProvider.java](src/main/java/br/com/gabrielmartins/gestao_vagas/providers/JWTProvider.java#L1) e [JWTCandidateProvider.java](src/main/java/br/com/gabrielmartins/gestao_vagas/providers/JWTCandidateProvider.java#L1)

**Próximos passos & melhorias sugeridas**

- Adicionar um `Dockerfile` para empacotar a aplicação e permitir execução via `docker-compose` completa.
- Centralizar configuração de segredos (ex.: HashiCorp Vault, AWS Secrets Manager) para não usar variáveis de ambiente em texto plano em produção.
- Implementar monitoramento de erro (Sentry) e CI que rode `./mvnw test` e cobertura (`jacoco`) em cada PR.
- Adicionar testes de integração que rodem contra uma instância de PostgreSQL em CI usando Testcontainers.

---
