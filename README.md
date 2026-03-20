# CoopVote API - Horacio Barros

API REST em Java com Spring Boot para gerenciamento de pautas, sessões de votação e votos em contexto cooperativista.

Desenvolvido por **Horacio Barros**.

## Visão geral

A solução implementa:

- cadastro de novas pautas
- abertura de sessão de votação com duração informada ou 1 minuto por padrão
- recebimento de votos `SIM` / `NAO`
- garantia de um voto por associado em cada pauta
- apuração de resultados
- persistência em PostgreSQL
- documentação OpenAPI / Swagger
- camada extra de telas em JSON para o cliente mobile montar interfaces dinamicamente
- client fake de validação de CPF como bônus

## Tecnologias

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Bean Validation
- Flyway
- PostgreSQL
- H2 para testes
- springdoc OpenAPI
- JUnit 5 / MockMvc

## Como importar no Eclipse

1. Baixe e descompacte o zip.
2. No Eclipse, use `File > Import > Existing Maven Projects`.
3. Selecione a pasta `coopvote-horacio`.
4. Aguarde o Maven baixar as dependências.
5. Suba o PostgreSQL com Docker.
6. Rode a classe `CoopVoteHoracioApplication` como Java Application.

## Como subir o PostgreSQL

Na raiz do projeto:

```bash
docker compose up -d
```

O container será criado com:
- banco: `coopvote`
- usuário: `coopvote`
- senha: `coopvote`

## Configuração da aplicação

As propriedades padrão estão em `src/main/resources/application.yml`.

- URL principal: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`

## Observações sobre o bônus do CPF

Por padrão, a validação fake de CPF está habilitada:

```yaml
coopvote:
  cpf-validation:
    enabled: true
```

Comportamento:
- CPF malformado ou inválido -> HTTP `404`
- CPF válido, mas não autorizado aleatoriamente -> HTTP `403`
- CPF válido e autorizado -> voto aceito

Se quiser desabilitar a validação fake para testes manuais locais, altere:

```yaml
coopvote:
  cpf-validation:
    enabled: false
```

## Exemplo de fluxo principal

### 1. Criar pauta

`POST /api/v1/pautas`

```json
{
  "titulo": "Aprovação do orçamento anual",
  "descricao": "Pauta para aprovação do orçamento de 2026"
}
```

### 2. Abrir sessão

`POST /api/v1/pautas/1/sessao`

```json
{
  "duracaoSegundos": 120
}
```

### 3. Votar

`POST /api/v1/pautas/1/votos`

```json
{
  "associadoId": "assoc-001",
  "cpf": "52998224725",
  "voto": "SIM"
}
```

### 4. Consultar resultado

`GET /api/v1/pautas/1/resultado`

## Endpoints principais

### Domínio
- `POST /api/v1/pautas`
- `GET /api/v1/pautas`
- `GET /api/v1/pautas/{id}`
- `POST /api/v1/pautas/{id}/sessao`
- `GET /api/v1/pautas/{id}/sessao`
- `POST /api/v1/pautas/{id}/votos`
- `GET /api/v1/pautas/{id}/resultado`

### Mobile / Telas JSON
- `GET /api/v1/mobile/home`
- `GET /api/v1/mobile/screens/pauta/nova`
- `GET /api/v1/mobile/screens/pautas/abrir-sessao`
- `GET /api/v1/mobile/screens/pautas/votar`
- `GET /api/v1/mobile/screens/pautas/{id}/votar`
- `GET /api/v1/mobile/screens/pautas/{id}/resultado`

## Como rodar os testes

```bash
mvn test
```

## Decisões técnicas

- **PostgreSQL** foi usado para garantir persistência real após restart.
- **Flyway** foi escolhido para versionamento e reprodutibilidade do banco.
- A sessão é considerada aberta ou encerrada com base em timestamp (`fechaEm`), evitando complexidade desnecessária com jobs.
- A proteção contra voto duplicado foi implementada em dois níveis: regra de negócio e `unique constraint` no banco.
- A solução inclui uma **camada mobile-first** com telas em JSON, atendendo diretamente ao anexo do desafio.
- A API foi versionada via URI com `/api/v1`, por ser simples e explícita.

## Scripts auxiliares

Veja a pasta `scripts/`:
- `create_database_user.sql`
- `sample_requests.http`

## Autor

**Horacio Barros**
