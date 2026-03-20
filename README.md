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

Plano de teste: 
Roteiro de validação da CoopVote API
1. Confirmo que a aplicação está no ar

Abro:

http://localhost:8080/swagger-ui/index.html

Valido que o Swagger carregou normalmente.

No banco, confiro se existem as tabelas:

select * from flyway_schema_history;
select * from pauta;
select * from sessao_votacao;
select * from voto;
2. Cadastro uma pauta

Faço um POST para:

http://localhost:8080/api/v1/pautas

Com o body:

{
  "titulo": "Aprovação do orçamento anual",
  "descricao": "Deliberação sobre o orçamento de 2026"
}

Espero receber algo nessa linha:

{
  "id": 1,
  "titulo": "Aprovação do orçamento anual",
  "descricao": "Deliberação sobre o orçamento de 2026",
  "createdAt": "2026-03-20T10:00:00"
}

No banco, valido:

select * from pauta order by id desc;
3. Abro a sessão da pauta

Faço um POST para:

http://localhost:8080/api/v1/pautas/1/sessao

Com body explícito:

{
  "duracaoSegundos": 120
}

Espero algo como:

{
  "id": 1,
  "pautaId": 1,
  "status": "ABERTA",
  "abertaEm": "2026-03-20T10:01:00",
  "fechaEm": "2026-03-20T10:03:00"
}

Depois valido no banco:

select * from sessao_votacao where pauta_id = 1;
4. Registro o primeiro voto

Faço um POST para:

http://localhost:8080/api/v1/pautas/1/votos

Com body:

{
  "associadoId": "1001",
  "cpf": "12345678901",
  "voto": "SIM"
}

Espero um retorno de sucesso, algo como:

{
  "id": 1,
  "pautaId": 1,
  "sessaoId": 1,
  "associadoId": "1001",
  "cpf": "12345678901",
  "voto": "SIM",
  "votadoEm": "2026-03-20T10:01:20"
}

No banco:

select * from voto where pauta_id = 1;
5. Registro o segundo voto

Faço outro POST:

http://localhost:8080/api/v1/pautas/1/votos

Com body:

{
  "associadoId": "1002",
  "cpf": "98765432100",
  "voto": "NAO"
}

Espero sucesso.

Depois consulto no banco:

select * from voto where pauta_id = 1 order by id;
6. Consulto o resultado parcial

Faço um GET para:

http://localhost:8080/api/v1/pautas/1/resultado

Espero algo como:

{
  "pautaId": 1,
  "titulo": "Aprovação do orçamento anual",
  "statusSessao": "ABERTA",
  "totalSim": 1,
  "totalNao": 1,
  "totalVotos": 2,
  "resultado": "REJEITADA"
}

Se a regra de empate estiver como rejeição, esse retorno está correto.

7. Valido bloqueio de voto duplicado

Faço novamente:

POST http://localhost:8080/api/v1/pautas/1/votos

Com o mesmo body do associado 1001:

{
  "associadoId": "1001",
  "cpf": "12345678901",
  "voto": "SIM"
}

Espero erro de negócio, por exemplo:

{
  "timestamp": "2026-03-20T10:02:00",
  "status": 409,
  "error": "Conflict",
  "message": "O associado já votou nesta pauta",
  "path": "/api/v1/pautas/1/votos"
}

No banco, confirmo que continua existindo apenas um voto desse associado:

select * from voto where pauta_id = 1 and associado_id = '1001';
8. Valido pauta inexistente

Faço:

GET http://localhost:8080/api/v1/pautas/999/resultado

Espero:

{
  "status": 404,
  "message": "Pauta não encontrada"
}

Também valido:

POST http://localhost:8080/api/v1/pautas/999/sessao

e

POST http://localhost:8080/api/v1/pautas/999/votos

Esperando 404 nos dois casos.

9. Valido sessão duplicada

Faço novamente:

POST http://localhost:8080/api/v1/pautas/1/sessao

Com body:

{
  "duracaoSegundos": 60
}

Espero erro, algo como:

{
  "status": 409,
  "message": "Já existe sessão aberta para esta pauta"
}
10. Valido expiração da sessão

Crio outra pauta:

POST http://localhost:8080/api/v1/pautas

Body:

{
  "titulo": "Pauta de teste de expiração",
  "descricao": "Sessão curta para validar encerramento"
}

Supondo que volte id = 2, abro a sessão com poucos segundos:

POST http://localhost:8080/api/v1/pautas/2/sessao

Body:

{
  "duracaoSegundos": 5
}

Aguardo passar o tempo de expiração e tento votar:

POST http://localhost:8080/api/v1/pautas/2/votos

Body:

{
  "associadoId": "2001",
  "cpf": "12312312312",
  "voto": "SIM"
}

Espero erro de sessão encerrada:

{
  "status": 409,
  "message": "A sessão de votação está encerrada"
}
11. Valido payload inválido

Faço:

POST http://localhost:8080/api/v1/pautas/1/votos

Com body inválido:

{
  "associadoId": "",
  "cpf": "12345678901",
  "voto": "TALVEZ"
}

Espero 400 Bad Request, com mensagem de validação.

12. Valido persistência após restart

Com os dados já criados, paro a aplicação e subo novamente.

Depois consulto:

GET http://localhost:8080/api/v1/pautas
GET http://localhost:8080/api/v1/pautas/1/resultado

No banco, confirmo:

select * from pauta order by id;
select * from sessao_votacao order by id;
select * from voto order by id;

Espero encontrar tudo persistido normalmente.

13. Valido os endpoints mobile
Home

Faço:

GET http://localhost:8080/api/v1/mobile/home

Espero um JSON com opções de navegação.

Tela de nova pauta

Faço:

GET http://localhost:8080/api/v1/mobile/screens/pauta/nova

Espero um JSON com tipo = FORMULARIO.

Tela para abrir sessão

Faço:

GET http://localhost:8080/api/v1/mobile/screens/pautas/abrir-sessao

Espero um JSON com tipo = SELECAO.

Tela de votação

Faço:

GET http://localhost:8080/api/v1/mobile/screens/pautas/1/votar

Espero a descrição da tela de voto em JSON.

14. Valido o client fake de CPF

Faço alguns POSTs de voto em uma pauta com sessão aberta, alterando o CPF, por exemplo:

{
  "associadoId": "3001",
  "cpf": "11111111111",
  "voto": "SIM"
}

Depois:

{
  "associadoId": "3002",
  "cpf": "22222222222",
  "voto": "SIM"
}

Depois:

{
  "associadoId": "3003",
  "cpf": "33333333333",
  "voto": "NAO"
}

Espero ver, conforme a aleatoriedade do fake:

sucesso

403 para UNABLE_TO_VOTE

404 para CPF inválido

15. Conferência final no banco

No DBeaver, executo:

select * from pauta order by id;
select * from sessao_votacao order by id;
select * from voto order by id;
select pauta_id, opcao, count(*) 
from voto 
group by pauta_id, opcao
order by pauta_id, opcao;
Sequência compacta para demonstração

Para demonstrar faça ordem:

POST /api/v1/pautas
POST /api/v1/pautas/1/sessao
POST /api/v1/pautas/1/votos   (SIM)
POST /api/v1/pautas/1/votos   (NAO)
GET  /api/v1/pautas/1/resultado
POST /api/v1/pautas/1/votos   (duplicado)
GET  /api/v1/mobile/home
GET  /api/v1/mobile/screens/pauta/nova
## Autor

**Horacio Barros**
