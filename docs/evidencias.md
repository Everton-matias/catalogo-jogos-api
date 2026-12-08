# Evidências de execução

Validação realizada em 8 de dezembro de 2026 em Windows, com Java 21.0.13.1, Maven 3.9.16, Spring Boot 4.0.10, Docker Engine 29.5.2, Docker Compose 5.1.4 e PostgreSQL 17.12. As saídas abaixo foram abreviadas para destacar os resultados. Os comandos para reprodução estão no [README](../README.md).

## Build e testes automatizados

O Maven compilou a aplicação, executou 14 testes e gerou `target/catalogo-jogos.jar`.

```text
JogoControllerTest: Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
JogoServiceTest: Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Os oito testes de Service cobrem cinco operações bem-sucedidas e três erros com IDs inexistentes. Os seis testes de Controller verificam criação, listagem, ausência de registro, exclusão e duas formas de entrada inválida. O Java 21 exibiu o aviso de carregamento dinâmico do agente do Mockito e todos os testes foram executados com sucesso.

## JAR fora da IDE e Docker Compose

O PostgreSQL foi iniciado com `docker compose up -d --wait db`. Em seguida, `java -jar target/catalogo-jogos.jar` iniciou a API no Windows, conectou ao PostgreSQL e aceitou o cadastro do jogo. A validação usou portas locais alternativas (`18082` para o JAR, `18081` para a API em container e `15476` para o PostgreSQL no host).

```text
JAR no Windows: GET /actuator/health -> HTTP 200 {"groups":["liveness","readiness"],"status":"UP"}
JAR no Windows: POST /jogos -> HTTP 201, Location: /jogos/1
```

Após `docker compose up -d --build --wait`, o Compose mostrou a API em execução e o banco saudável. A API em container consultou o registro criado pelo JAR, confirmou a atualização e rejeitou entradas inválidas.

```text
api   Up            127.0.0.1:18081->8080/tcp
db    Up (healthy)  127.0.0.1:15476->5432/tcp

GET /actuator/health -> HTTP 200 {"groups":["liveness","readiness"],"status":"UP"}
GET /jogos           -> HTTP 200
GET /jogos/1         -> HTTP 200
PUT /jogos/1         -> HTTP 200
POST /jogos          -> HTTP 400 (campo inválido)
POST /jogos          -> HTTP 400 (JSON malformado)
```

## Persistência e logs

Os containers foram removidos com `docker compose down` e recriados com `docker compose up -d --wait`, preservando o volume do PostgreSQL. A busca continuou retornando o jogo com a plataforma `Switch` aplicada antes da recriação. A exclusão retornou `204`, e a busca seguinte retornou `404`.

```text
GET /jogos/1    -> HTTP 200 após recriar os containers, com plataforma Switch
DELETE /jogos/1 -> HTTP 204
GET /jogos/1    -> HTTP 404
```

Os logs coletados incluíram `Jogo cadastrado. id=1` e `Jogo excluído. id=1`. A busca pelos valores usados como senha temporária e como marcador no corpo inválido não encontrou correspondências nos logs verificados. Os containers e o volume criados exclusivamente para a validação foram descartados ao final.

## Teste manual no ambiente local

Em 8 de dezembro de 2026, a API foi iniciada com Docker Compose no Windows, usando Java 21.0.12.1, Maven 3.10.2, Docker Engine 29.9.3, Spring Boot 4.0.10 e PostgreSQL 17. O PostgreSQL local já ocupava a porta `5432`; por isso, o banco do Compose foi publicado na porta `5433`. A API permaneceu disponível na porta `8080`. O `.env` local foi criado para a execução e não contém credenciais nesta documentação.

As chamadas foram realizadas no PowerShell com `Invoke-RestMethod`. A verificação de saúde retornou `UP`; a listagem inicialmente estava vazia. Depois do cadastro, a listagem e a busca por ID confirmaram o jogo Celeste:

```text
GET /actuator/health -> {"groups":["liveness","readiness"],"status":"UP"}
GET /jogos           -> []
POST /jogos          -> id=1, Celeste, PC, Plataforma, 2018
GET /jogos            -> id=1, Celeste, PC, Plataforma, 2018
GET /jogos/1          -> id=1, Celeste, PC, Plataforma, 2018
```

Em seguida, outro registro foi criado, consultado, atualizado e excluído:

```text
POST /jogos          -> id=2, Hades, PC, Roguelike, 2020
GET /jogos/2         -> id=2, Hades, PC, Roguelike, 2020
PUT /jogos/2         -> id=2, Hades, PlayStation 5, Roguelike, 2020
DELETE /jogos/2      -> sem corpo de resposta no PowerShell (HTTP 204)
```

Uma tentativa inicial de envio com `curl.exe` produziu JSON malformado por causa do escape das aspas no PowerShell e retornou `400 Bad Request`. O cadastro funcionou após enviar o corpo JSON com `ConvertTo-Json` e `Invoke-RestMethod`.

Também foram executados testes de validação e de persistência:

```text
POST /jogos com anoLancamento=1949 -> HTTP 400
POST /jogos com anoLancamento=2101 -> HTTP 400
POST /jogos com anoLancamento=1950 -> aceito, ID 3
POST /jogos com anoLancamento=2100 -> aceito, ID 4
POST /jogos com título=120, plataforma=60 e gênero=60 caracteres -> aceito, ID 5
GET /jogos/99999                    -> HTTP 404
docker compose restart api          -> serviço reiniciado
GET /actuator/health                -> status UP após o reinício
GET /jogos/1                        -> Celeste continua cadastrado após o reinício
```

Os anos `1949` e `2101` foram rejeitados por estarem fora do intervalo permitido (`1950` a `2100`); os limites válidos `1950` e `2100` foram aceitos. Também foram aceitos os tamanhos máximos do título (120 caracteres), da plataforma (60) e do gênero (60). Os registros temporários de IDs 3, 4 e 5 foram excluídos após os testes. A listagem e a busca por ID após o reinício confirmaram que o jogo persistiu no PostgreSQL.
