# Trabalho Individual de Pesquisa — Catálogo de Jogos

API REST de catálogo de jogos em Spring Boot. O projeto aplica testes automatizados, empacotamento executável, configuração externa, Docker e observabilidade. A pesquisa e o estudo de caso estão no [relatório](docs/relatorio.md).

## Pré-requisitos

- JDK 21 e Maven 3.9 ou superior para executar `mvn`.
- Docker com Compose para iniciar o PostgreSQL e a API em containers.

## Executar os testes e gerar o JAR

Execute na raiz do repositório. Os testes não dependem do PostgreSQL nem de Docker.

```sh
mvn clean package
```

O Maven executa os testes de Service e Controller e gera `target/catalogo-jogos.jar`. Para rodar só os testes, use `mvn test`.

## Rodar a API e o PostgreSQL com Docker Compose

No PowerShell, copie o arquivo de exemplo.

```powershell
Copy-Item .env.example .env
```

Em Linux ou macOS, use `cp .env.example .env`. Abra `.env` em um editor e preencha `DB_PASSWORD` com uma senha local. A aplicação usa `DB_NAME` e `DB_USER` para definir o nome do banco e o usuário no ambiente Compose. Os valores padrão já constam no exemplo.

Depois de gerar o JAR, execute:

```sh
docker compose up -d --build
docker compose ps
docker compose logs --tail=50 api
curl http://localhost:8080/actuator/health
```

No Windows PowerShell, use `curl.exe` no lugar de `curl`. A aplicação leva alguns segundos para iniciar. O Actuator informa `"status":"UP"` quando os indicadores configurados estão saudáveis. Se mudar `API_PORT` no `.env`, ajuste a URL dos exemplos. A API e a porta do banco ficam disponíveis apenas pela interface local do computador. Dentro da rede Compose, a API conecta ao serviço `db` pela porta `5432`.

Para encerrar, execute `docker compose down`. O volume `postgres-dados` continua disponível para a próxima inicialização.

## Rodar o JAR diretamente, fora da IDE

Use um PostgreSQL existente ou inicie apenas o banco pelo Docker Compose. Se for usar o Compose, configure `DB_PASSWORD` no terminal ou no arquivo `.env` **antes de iniciar o banco**. Se ainda não tiver um `.env`, copie `.env.example` para `.env` e preencha a senha.

```sh
docker compose up -d --wait db
```

Caso a API em container já esteja usando a porta, pare apenas esse serviço com `docker compose stop api`.

Para executar o JAR no PowerShell, configure o endereço, o usuário e a senha do PostgreSQL. Se iniciou o banco pelo Compose, use as mesmas credenciais que configurou naquele passo.

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/catalogo_jogos'
$env:DB_USER = 'catalogo'
$env:DB_PASSWORD = '<senha local configurada no PostgreSQL>'
$env:SERVER_ADDRESS = '127.0.0.1'
java -jar target/catalogo-jogos.jar
```

Em Bash ou Zsh:

```sh
export DB_URL='jdbc:postgresql://localhost:5432/catalogo_jogos'
export DB_USER='catalogo'
export DB_PASSWORD='<senha local configurada no PostgreSQL>'
export SERVER_ADDRESS='127.0.0.1'
java -jar target/catalogo-jogos.jar
```

Se `DB_PORT` ou `DB_NAME` foi alterado, ajuste `DB_URL`. O arquivo `.env` é lido pelo Compose. Para o processo Java, defina as variáveis no terminal como nos exemplos. Caso necessário, defina também `SERVER_PORT` para alterar a porta HTTP do JAR. Use `Ctrl+C` para encerrar o processo.

## Endpoints

| Método | Rota | Operação | Resposta de sucesso |
| --- | --- | --- | --- |
| `POST` | `/jogos` | Cadastrar | `201 Created`, com `Location` |
| `GET` | `/jogos` | Listar em ordem de ID | `200 OK` |
| `GET` | `/jogos/{id}` | Buscar por ID | `200 OK` |
| `PUT` | `/jogos/{id}` | Atualizar todos os campos | `200 OK` |
| `DELETE` | `/jogos/{id}` | Excluir | `204 No Content` |
| `GET` | `/actuator/health` | Consultar a saúde da aplicação | `200 OK` quando saudável |

Exemplo de corpo JSON para `POST` e `PUT` com o cabeçalho `Content-Type: application/json`.

```json
{
  "titulo": "Celeste",
  "plataforma": "PC",
  "genero": "Plataforma",
  "anoLancamento": 2018
}
```

Os quatro campos são obrigatórios. O título aceita até 120 caracteres, a plataforma e o gênero até 60, e o ano deve estar entre 1950 e 2100. A API retorna `400 Bad Request` para um corpo inválido e `404 Not Found` para operações sobre um ID inexistente.

Exemplo de cadastro no PowerShell:

```powershell
$jogo = @{ titulo = 'Celeste'; plataforma = 'PC'; genero = 'Plataforma'; anoLancamento = 2018 } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/jogos' -ContentType 'application/json' -Body $jogo
```

Os logs registram as operações de gravação com o ID do jogo, sem incluir credenciais ou o corpo da requisição.
