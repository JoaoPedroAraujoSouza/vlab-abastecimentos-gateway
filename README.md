# VLAB Abastecimentos Gateway

API mínima viável para ingestão, validação, persistência e consulta de abastecimentos de uma frota nacional.

Projeto desenvolvido para desafio técnico backend Java/Spring. A estrutura base foi gerada com JHipster 8.x e as regras específicas do domínio foram implementadas manualmente.

## Stack

- Java 21 LTS
- JHipster 8.11.0
- Spring Boot 3.x
- Maven
- PostgreSQL via Docker
- Liquibase
- Docker e Docker Compose
- Spring Data JPA
- JHipster Criteria
- Bean Validation
- MapStruct
- JUnit 5
- Mockito
- Spring Boot Actuator

## Como rodar

### Pré-requisitos

- Java 17+ compatível com JHipster 8.x
- Docker
- Docker Compose

Durante o desenvolvimento foi usado Java 21.

### 1. Gerar imagem Docker da aplicação

Na raiz do projeto:

```bash
./mvnw -Pprod -DskipTests jib:dockerBuild
```

No Windows PowerShell:

```powershell
.\mvnw -Pprod -DskipTests jib:dockerBuild
```

Esse comando gera a imagem local:

```text
vlababastecimentosgateway
```

### 2. Subir aplicação e PostgreSQL

Na raiz do projeto:

```bash
docker compose up -d
```

O arquivo `docker-compose.yml` da raiz reutiliza a configuração Docker gerada pelo JHipster em `src/main/docker/app.yml`.

### 3. Verificar containers

```bash
docker compose ps
```

Resultado esperado:

```text
app          healthy
postgresql   healthy
```

### 4. Health check

```bash
curl http://localhost:8080/management/health
```

Resposta esperada:

```json
{
  "status": "UP"
}
```

Health check customizado de abastecimentos:

```bash
curl http://localhost:8080/management/health/abastecimento
```

Resposta esperada:

```json
{
  "status": "UP"
}
```

Dependendo da configuração de detalhes do Actuator, a resposta também pode exibir detalhes como tabela verificada e quantidade de registros.

### 5. Encerrar ambiente

```bash
docker compose down
```

## Modelo JDL

O domínio foi definido no arquivo:

```text
modelo.jdl
```

O JDL declara:

- entidade `Abastecimento`
- enum `TipoCombustivel`
- DTO com MapStruct
- service class
- paginação
- filtros Criteria

A entidade foi gerada com:

```bash
jhipster jdl modelo.jdl
```

## Endpoints implementados

### Criar abastecimento

```http
POST /api/v1/abastecimentos
```

Exemplo de payload:

```json
{
  "idPosto": 1,
  "dataHora": "2026-05-18T12:00:00Z",
  "tipoCombustivel": "GASOLINA",
  "precoPorLitro": 6.2,
  "volumeAbastecido": 40.5,
  "cpfMotorista": "52998224725"
}
```

Exemplo de resposta:

```json
{
  "id": 1001,
  "idPosto": 1,
  "dataHora": "2026-05-18T12:00:00Z",
  "tipoCombustivel": "GASOLINA",
  "precoPorLitro": 6.2,
  "volumeAbastecido": 40.5,
  "cpfMotorista": "52998224725",
  "improperData": false
}
```

### Regra de anomalia

A flag `improperData` é calculada no `AbastecimentoService`.

Médias mockadas:

| Combustível | Média |
| ----------- | ----: |
| GASOLINA    |  6.00 |
| ETANOL      |  4.20 |
| DIESEL      |  6.50 |

Regra aplicada:

```text
limite = média * 1.25
```

Se `precoPorLitro >= limite`, então `improperData = true`.

Exemplo:

```json
{
  "idPosto": 1,
  "dataHora": "2026-05-18T13:00:00Z",
  "tipoCombustivel": "GASOLINA",
  "precoPorLitro": 8.0,
  "volumeAbastecido": 35.0,
  "cpfMotorista": "52998224725"
}
```

Como gasolina tem média `6.00`, o limite é `7.50`. Portanto `8.00` retorna:

```json
{
  "improperData": true
}
```

### Listar abastecimentos

```http
GET /api/v1/abastecimentos
```

Com paginação e ordenação:

```http
GET /api/v1/abastecimentos?page=0&size=20&sort=dataHora,desc
```

A resposta usa o padrão JHipster, incluindo header:

```http
X-Total-Count
```

### Filtros Criteria

Exemplos:

```http
GET /api/v1/abastecimentos?tipoCombustivel.equals=GASOLINA
```

```http
GET /api/v1/abastecimentos?dataHora.greaterThanOrEqual=2026-01-01T00:00:00Z
```

```http
GET /api/v1/abastecimentos?dataHora.lessThanOrEqual=2026-12-31T23:59:59Z
```

Os filtros usam `AbastecimentoCriteria` e `AbastecimentoQueryService`, gerados pelo JHipster a partir da opção `filter Abastecimento` no JDL.

### Histórico por CPF do motorista

```http
GET /api/v1/motoristas/{cpf}/historico
```

Exemplo:

```http
GET /api/v1/motoristas/52998224725/historico
```

Retorna todos os abastecimentos do CPF informado, ordenados por `dataHora desc`.

Caso não existam registros para o CPF, retorna:

```http
200 OK
```

com body:

```json
[]
```

## Validações

As validações foram aplicadas no `AbastecimentoDTO`.

| Campo              | Regra                                            |
| ------------------ | ------------------------------------------------ |
| `idPosto`          | obrigatório e maior que 0                        |
| `dataHora`         | obrigatório, `Instant`, não pode ser futuro      |
| `tipoCombustivel`  | obrigatório, enum `GASOLINA`, `ETANOL`, `DIESEL` |
| `precoPorLitro`    | obrigatório, `BigDecimal`, maior que 0           |
| `volumeAbastecido` | obrigatório, `BigDecimal`, maior que 0           |
| `cpfMotorista`     | obrigatório, validado com `@CPF`                 |
| `improperData`     | calculado pela aplicação                         |

`improperData` não é obrigatório no payload porque não deve ser fonte de verdade do cliente. O valor é sempre recalculado no service antes da persistência.

## Bônus implementados

### 1. Testes automatizados

Foram adicionados testes unitários para validação e regra de negócio.

Rodar testes específicos:

```bash
./mvnw "-Dtest=AbastecimentoDTOTest,AbastecimentoServiceTest" test
```

No Windows PowerShell:

```powershell
.\mvnw "-Dtest=AbastecimentoDTOTest,AbastecimentoServiceTest" test
```

Testes adicionados:

- `AbastecimentoDTOTest`
  - valida que CPF inválido gera violação em `cpfMotorista`
- `AbastecimentoServiceTest`
  - valida que gasolina com preço `8.00` marca `improperData = true`
  - valida que gasolina com preço `6.20` marca `improperData = false`

### 2. HealthIndicator customizado

Foi implementado um health check customizado para o domínio de abastecimentos:

```text
AbastecimentoHealthIndicator
```

Ele executa:

```java
abastecimentoRepository.count()
```

Se a consulta funcionar, o componente retorna `UP`.

Isso valida que:

- o banco está acessível;
- a tabela `abastecimento` existe;
- o repository principal da entidade funciona;
- o Liquibase aplicou a migration necessária.

Endpoint:

```http
GET /management/health/abastecimento
```

Também foi configurado o Actuator no profile `prod` para expor componentes e detalhes de health.

## Testes manuais realizados

Foram testados manualmente via Postman/curl:

- `GET /api/v1/abastecimentos` retornando lista vazia
- `POST /api/v1/abastecimentos` com preço normal retornando `improperData = false`
- `POST /api/v1/abastecimentos` com preço anômalo retornando `improperData = true`
- `GET /api/v1/abastecimentos?page=0&size=20&sort=dataHora,desc`
- filtro `tipoCombustivel.equals=GASOLINA`
- filtro `tipoCombustivel.equals=DIESEL`
- `GET /api/v1/motoristas/{cpf}/historico`
- histórico de CPF inexistente retornando `200 OK` com lista vazia
- CPF inválido retornando `400 Bad Request`
- preço zero retornando `400 Bad Request`
- volume zero retornando `400 Bad Request`
- data futura retornando `400 Bad Request`
- enum inválido retornando `400 Bad Request`
- `GET /management/health`
- `GET /management/health/abastecimento`

## O que foi gerado pelo JHipster

O JHipster gerou:

- estrutura base Spring Boot
- configuração Maven
- configuração Docker em `src/main/docker`
- PostgreSQL via container
- Liquibase
- configuração base de segurança JWT
- entidade `Abastecimento`
- enum `TipoCombustivel`
- DTO
- mapper MapStruct
- repository Spring Data JPA
- service class
- query service
- criteria
- resource REST base
- testes gerados para entidade/DTO/mapper
- health check base via Actuator

## O que foi implementado ou alterado manualmente

Foi implementado ou alterado manualmente:

- `modelo.jdl`
- validações adicionais no `AbastecimentoDTO`
  - `@PastOrPresent`
  - `@Positive`
  - `@CPF`
  - remoção da obrigatoriedade de `improperData` no payload
- regra de negócio de `improperData` no `AbastecimentoService`
- recálculo de `improperData` em `save`, `update` e `partialUpdate`
- rota versionada `/api/v1/abastecimentos`
- query por CPF no `AbastecimentoRepository`
- método de histórico por CPF no `AbastecimentoService`
- controller manual `MotoristaResource`
- liberação explícita dos endpoints obrigatórios em `SecurityConfiguration`
- `docker-compose.yml` na raiz
- testes unitários de CPF e regra de anomalia
- `AbastecimentoHealthIndicator`
- configuração de exposição de health components no `application-prod.yml`

## Decisões técnicas

### Aplicação monolítica

Apesar do termo "API Gateway", foi usada uma aplicação JHipster monolítica.

Motivo: o desafio pede uma API mínima viável para ingestão, validação, persistência e consulta. Não há requisito real de arquitetura distribuída, registry ou microservices.

### JWT

O projeto foi gerado com JWT porque o fluxo do JHipster utilizado não ofereceu opção sem autenticação.

Como autenticação não faz parte do núcleo obrigatório, foram liberados explicitamente:

- `POST /api/v1/abastecimentos`
- `GET /api/v1/abastecimentos`
- `GET /api/v1/motoristas/{cpf}/historico`

O restante de `/api/**` permanece protegido.

### Regra no Service

A regra de `improperData` foi implementada no `AbastecimentoService`.

Motivo: é regra de negócio. O controller deve lidar com HTTP, a entidade representa persistência e o repository acessa banco.

### CPF como String

CPF foi modelado como `String`.

Motivo: CPF não é valor numérico para cálculo, pode conter zeros à esquerda e precisa de validação semântica com `@CPF`.

### `idPosto` como Long

`idPosto` foi modelado como `Long`.

Motivo: o desafio não exige cadastro de postos nem relacionamento com entidade `Posto`.

### Histórico em controller separado

O endpoint de histórico foi implementado em `MotoristaResource`.

Motivo: ele representa uma consulta por motorista, não uma operação CRUD padrão de `Abastecimento`.

### HealthIndicator por repository

O HealthIndicator customizado usa `AbastecimentoRepository.count()`.

Motivo: é uma verificação simples e objetiva de que banco, tabela e repository principal estão acessíveis.

## Pendências e trade-offs

- As médias de combustível estão mockadas no `AbastecimentoService`.
  - Em uma versão futura, poderiam vir de configuração externa, tabela de referência ou serviço de precificação.
- Não foram implementados API Key nem Datafaker.
  - Foram escolhidos os bônus de testes automatizados e HealthIndicator customizado por estarem mais ligados ao núcleo do desafio.
- A configuração Docker é adequada para desenvolvimento/desafio, não endurecida para produção.
- O PostgreSQL usa configuração de desenvolvimento gerada pelo JHipster.
- A imagem Docker da aplicação precisa ser gerada antes do `docker compose up`, usando `jib:dockerBuild`.
- O projeto manteve parte da estrutura padrão do JHipster, incluindo recursos de usuário/autenticação, mesmo não sendo foco do desafio.

## Commits incrementais

O desenvolvimento foi separado em commits pequenos e rastreáveis:

```text
chore: update npm lockfile after JHipster generation
feat: define abastecimento domain model with JDL
feat: generate abastecimento entity from JDL
feat: add abastecimento DTO validation rules
feat: calculate improper data flag in service
feat: expose abastecimento endpoints under api v1
feat: add motorista abastecimento history endpoint
feat: allow public access to required api endpoints
chore: add root docker compose entrypoint
test: cover abastecimento validation and anomaly rule
feat: add custom abastecimento health indicator
```
