# Trabalho Individual de Pesquisa e Aplicação — Aulas 10 e 11

- **Aluno** — Everton Matias da Silva
- **Matrícula** - 01797622
- **Projeto** — Catálogo de Jogos
- **Tema** — Testes automatizados, aplicação executável, Docker e observabilidade em uma API Spring Boot

## 1. Introdução

Uma API que funciona no computador de quem a desenvolveu pode depender da IDE, de credenciais locais ou de um banco configurado manualmente. Para executá-la em outro ambiente com confiança, é necessário testar seus comportamentos, empacotar o código, configurar dependências externamente e oferecer meios de acompanhar a aplicação em execução. No catálogo de jogos, esses conceitos aparecem nos testes de Service e Controller, no JAR executável, no Docker Compose, nos logs e no endpoint de saúde.

O catálogo permite cadastrar, listar, buscar, atualizar e excluir jogos. Cada jogo possui um identificador e quatro atributos: título, plataforma, gênero e ano de lançamento. `JogoController` recebe requisições HTTP, `JogoService` executa as operações e `JogoRepository` acessa o PostgreSQL via Spring Data JPA.

## 2. Pesquisa da Aula 10 — Testes automatizados

| Questão                              | Resposta e aplicação                                                                                                                                                                                                                           |
| ------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1. O que é um teste automatizado?    | Código que executa um cenário e compara o comportamento observado com o esperado. Um teste do catálogo verifica se uma busca por ID inexistente lança a exceção prevista.                                                                      |
| 2. Teste manual e automatizado       | No manual, uma pessoa executa e confere os passos, como fazer um cadastro em um cliente HTTP. No automatizado, o programa executa os passos e verifica o resultado de forma repetível. Automatizar permite detectar regressões a cada build.   |
| 3. Arrange, Act e Assert             | **Arrange** prepara dados e dependências. **Act** executa a operação. **Assert** verifica o resultado esperado e, quando relevante, a interação com dependências.                                                                              |
| 4. JUnit                             | O JUnit Jupiter identifica métodos anotados com `@Test`, permite executá-los com o motor de testes e fornece asserções como `assertEquals` e `assertThrows`.                                                                                   |
| 5. Mockito                           | Cria dependências simuladas, define seus retornos e verifica chamadas. Neste projeto ele controla as respostas do Repository quando o Service é testado.                                                                                       |
| 6. Mock                              | Objeto que simula uma dependência. O mock de `JogoRepository` fornece respostas controladas sem consultar um banco.                                                                                                                            |
| 7. Service e PostgreSQL              | Isolar a persistência permite testar a regra do Service com cenários determinísticos. A comunicação com um PostgreSQL real exige uma verificação de integração separada, como o CRUD via HTTP descrito nas evidências.                         |
| 8. `@Mock` e `@InjectMocks`          | `@Mock` cria o substituto de `JogoRepository`. `@InjectMocks` cria a instância real de `JogoService` e injeta o mock pelo construtor. `MockitoExtension` inicializa essas anotações antes dos testes.                                          |
| 9. `when`, `verify` e `assertThrows` | `when(...).thenReturn(...)` define um retorno para uma chamada simulada. `verify(...)` confere se a dependência recebeu a chamada esperada. `assertThrows(...)` valida o tipo de exceção lançado e devolve a exceção para outras verificações. |
| 10. Service e Controller             | O teste de Service inspeciona regras, retorno e interação com o Repository. O de Controller verifica o contrato HTTP, como validação JSON, status, cabeçalho `Location` e representação de erro.                                               |
| 11. MockMvc                          | Exercita a infraestrutura do Spring MVC com requisições simuladas. `@WebMvcTest` carrega o recorte web e `@MockitoBean` substitui o Service. Isso permite validar o Controller sem abrir uma porta de rede.                                    |
| 12. Cobertura e correção             | Cobertura mede código executado. Um teste pode passar por todas as linhas sem verificar o retorno ou sem testar dados de borda. A escolha dos cenários e as asserções determinam o que é verificado.                                           |

Fontes para esta seção: [JUnit User Guide][junit], [Mockito][mockito] e [Testing Spring Boot Applications][spring-test].

### Exemplo comentado de teste de Service

Trecho de [`JogoServiceTest`](../src/test/java/br/com/catalogo/jogos/jogo/JogoServiceTest.java). Os outros métodos exercitam busca, listagem, atualização e exclusão, incluindo três cenários de erro.

```java
@Test
void cadastraJogoValido() {
    // Arrange: prepara os dados e simula o retorno do Repository.
    JogoEntrada entrada = new JogoEntrada("  Hollow Knight  ", "PC", "Aventura", 2017);
    Jogo jogoSalvo = new Jogo("Hollow Knight", "PC", "Aventura", 2017);
    when(repository.save(any(Jogo.class))).thenReturn(jogoSalvo);

    // Act: chama o Service real com o Repository simulado.
    JogoResposta resposta = service.cadastrar(entrada);

    // Assert: confere a resposta e os dados enviados ao Repository.
    assertEquals("Hollow Knight", resposta.titulo());
    assertEquals(2017, resposta.anoLancamento());
    ArgumentCaptor<Jogo> captor = ArgumentCaptor.forClass(Jogo.class);
    verify(repository).save(captor.capture());
    assertEquals("Hollow Knight", captor.getValue().getTitulo());
    assertEquals("PC", captor.getValue().getPlataforma());
}
```

O retorno simulado permite inspecionar a resposta do Service sem conexão de banco. O captor verifica também que o Service enviou o título sem espaços extras para persistência. Assim o teste detecta uma regressão na normalização mesmo que o mock continue devolvendo um título correto.

## 3. Pesquisa da Aula 11 — Aplicação executável e Docker

| Questão                      | Resposta e aplicação                                                                                                                                                                                                    |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1. Build                     | Processo que transforma código e recursos em um artefato utilizável. No catálogo, reúne compilação, testes e empacotamento.                                                                                             |
| 2. `mvn clean package`       | `clean` remove resultados anteriores do build. `package` executa as fases anteriores do ciclo padrão, inclusive compilação e testes, e gera o artefato. O plugin do Spring Boot reempacota o JAR para execução.         |
| 3. JAR                       | Arquivo que reúne classes e recursos Java. O JAR executável do Spring Boot inclui o carregador, a aplicação, suas dependências e o servidor web embarcado.                                                              |
| 4. Execução sem IntelliJ     | Com Java compatível e o banco configurado, `java -jar target/catalogo-jogos.jar` inicia o servidor.                                                                                                                     |
| 5. Segredos no código        | Senhas versionadas podem acabar no histórico do Git, em cópias e em builds. O valor real deve vir do ambiente de execução. Em caso de exposição, é preciso revogar ou rotacionar o segredo.                             |
| 6. Variáveis de ambiente     | Permitem usar o mesmo JAR com configurações diferentes. `DB_URL`, `DB_USER` e `DB_PASSWORD` são resolvidas em `application.properties` na inicialização.                                                                |
| 7. Profiles do Spring        | Selecionam configurações e componentes por ambiente. Um profile `dev` poderia ativar configurações locais via `SPRING_PROFILES_ACTIVE=dev`. O catálogo usa a mesma configuração-base e muda seus valores pelo ambiente. |
| 8. Imagem e container        | Uma imagem é o artefato usado como base. Um container é uma instância dessa imagem, com configuração e estado de execução próprios.                                                                                     |
| 9. Instruções do Dockerfile  | `FROM` escolhe a base, `WORKDIR` define o diretório de trabalho, `COPY` inclui arquivos na imagem e `ENTRYPOINT` define o comando de início. `EXPOSE` informa a porta usada pela aplicação.                             |
| 10. Docker Compose           | Define aplicações com vários serviços em um arquivo. Aqui sobe o PostgreSQL e a API com rede, configuração e volume compartilhados pelo projeto Compose.                                                                |
| 11. `localhost` no container | Aponta para o próprio container. Para chegar ao banco na rede Compose, a API usa o nome DNS do serviço, `db`, em `jdbc:postgresql://db:5432/catalogo_jogos`.                                                            |
| 12. Volumes                  | Armazenam dados fora da camada gravável de um container. `postgres-dados` permite recriar o container do banco e reutilizar o catálogo gravado.                                                                         |
| 13. Função dos logs          | Registram eventos de execução e ajudam a diagnosticar falhas. O catálogo registra cadastros, atualizações e exclusões com o ID, além dos logs de inicialização fornecidos pelo Spring Boot.                             |
| 14. Dados nos logs           | Senhas, tokens, dados pessoais, cabeçalhos de autenticação e corpos de requisição com conteúdo sensível devem ficar fora dos logs.                                                                                      |
| 15. Spring Boot Actuator     | Fornece informações operacionais por endpoints como saúde e métricas. O catálogo expõe somente `health` via HTTP.                                                                                                       |
| 16. `/actuator/health`       | Resume o resultado dos indicadores de saúde habilitados, incluindo a conectividade do DataSource. `UP` indica que os indicadores avaliados responderam como esperado naquele momento.                                   |

Fontes para esta seção: [Maven][maven], [Spring Boot Maven Plugin][spring-maven], [configuração externa][spring-config], [profiles][spring-profiles], [Dockerfile][dockerfile], [rede do Compose][compose-network], [volumes][volumes], [logs][spring-logs] e [Actuator][actuator].

### Dockerfile comentado

```dockerfile
# Usa uma imagem base com o runtime Java 21.
FROM eclipse-temurin:21-jre
# Define o diretório de trabalho no container.
WORKDIR /app
# Copia o JAR executável produzido pelo Maven.
COPY target/catalogo-jogos.jar app.jar
# Documenta a porta interna usada pela aplicação.
EXPOSE 8080
# Inicia a aplicação sem depender de uma IDE.
ENTRYPOINT ["java", "-jar", "app.jar"]
```

O Compose constrói a imagem da API a partir desse arquivo. Definido em [`compose.yaml`](../compose.yaml), o serviço `db` usa a imagem oficial PostgreSQL 17, recebe as credenciais pelo ambiente e grava em `postgres-dados`. O serviço `api` usa o nome `db` como host e espera o banco ficar saudável usando `depends_on` com `service_healthy`. A checagem `pg_isready` verifica se o servidor aceita conexões, enquanto o próprio Spring testa o acesso com as credenciais configuradas. As portas publicadas estão restritas ao endereço local. [Ordem de inicialização no Docker Compose][compose-start].

## 4. Solução do estudo de caso — API de pedidos

| Medida                         | Problema e aplicação                                                                                                                                                                                                                      | Cuidados                                                                                                                 |
| ------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Testes de Service e Controller | A API de pedidos pode sofrer regressões silenciosas. O Service testaria pedidos válidos e violações de regras com o Repository simulado. O Controller testaria JSON, validação e códigos HTTP. No catálogo, a mesma estratégia usa jogos. | Incluir cenários de erro e complementar a simulação com verificações usando o banco real.                                |
| JAR executável                 | O projeto depende da IDE. `mvn clean package` gera o JAR e `java -jar` executa o mesmo artefato fora dela.                                                                                                                                | Conferir a versão do Java e registrar o resultado dos testes do build.                                                   |
| Configuração externa           | As credenciais estão gravadas em `application.properties`. O arquivo passa a referenciar variáveis como `DB_PASSWORD`, preenchidas apenas no ambiente de execução.                                                                        | Excluir `.env` do Git e substituir credenciais que já tenham sido expostas.                                              |
| Dockerfile                     | As máquinas têm instalações diferentes. A imagem contém o runtime Java e o JAR, reproduzindo o processo de início da API.                                                                                                                 | Usar uma versão compatível do Java no build e na imagem, manter a base atualizada e evitar incluir segredos no contexto. |
| Compose com PostgreSQL         | A API precisa de um banco acessível em outra máquina. O Compose cria os dois serviços. A API usa o nome do serviço `db` e aguarda sua disponibilidade.                                                                                    | Configurar host, portas e credenciais. Verificar o estado de saúde e a conectividade entre serviços.                     |
| Volume persistente             | Recriar o container do PostgreSQL pode descartar dados mantidos só no seu sistema de arquivos. O volume nomeado armazena o diretório de dados do banco.                                                                                   | Preservar o volume ao recriar os serviços e manter backups para dados de produção.                                       |
| Logs                           | Sem registro de eventos, fica difícil descobrir o ponto da falha. Logs de inicialização e operações com o ID do recurso ajudam a investigar.                                                                                              | Usar níveis adequados e evitar credenciais, tokens, dados pessoais e o corpo completo de pedidos.                        |
| Actuator                       | A equipe precisa conhecer o estado da API automaticamente. Consultar `/actuator/health` permite detectar falhas nos indicadores configurados.                                                                                             | Restringir endpoints e detalhes. Verificar regras de negócio em testes próprios.                                         |

## 5. Verificação da aprendizagem

1. **Dependência simulada no Service** — `JogoRepository`, que é o ponto de acesso à persistência.
2. **Mock sem comportamento configurado** — O Mockito usa sua resposta padrão. Conforme o tipo, ela pode ser zero, `false`, uma coleção vazia, `Optional.empty()` ou `null`. Configurar explicitamente o retorno esperado torna o cenário mais claro.
3. **`assertEquals` e `verify`** — A asserção compara valores. A verificação confirma uma chamada ao mock, com argumentos e quantidade esperados.
4. **Inicialização de um teste unitário** — O teste de Service instancia o objeto sob teste e suas dependências simuladas. Ele dispensa o contexto completo do Spring e um banco real.
5. **Diretório `target`** — Contém classes compiladas, classes de teste, relatórios do Surefire e o JAR gerado no empacotamento.
6. **JAR sem IDE** — O comando `java -jar` usa as informações do manifesto para executar a classe inicial indicada, e o carregador do Spring Boot disponibiliza as dependências empacotadas.
7. **Segredos no Dockerfile** — Valores usados em instruções podem ficar no histórico, nas camadas ou nos metadados. Fornecer as credenciais na execução evita incorporá-las à imagem.
8. **`localhost` na API em container** — É a interface de loopback do próprio container da API. O endereço do banco é `db` na rede Compose.
9. **Parar e remover um container** — Parar encerra seu processo e permite reiniciar a mesma instância. Remover apaga a instância e sua camada gravável. O volume nomeado pode continuar existindo.
10. **Banco sem volume persistente** — Se os dados estiverem apenas na camada gravável do container, serão perdidos quando ele for removido. Um volume anônimo, quando usado, precisa ser reaproveitado explicitamente.
11. **Limites de `UP`** — O status cobre os indicadores de saúde consultados. A correção do CRUD e das regras requer verificações próprias.
12. **Exposição do Actuator** — Alguns endpoints e detalhes podem divulgar informações operacionais. O catálogo expõe `health` sem detalhes e o Compose publica a porta apenas para acesso local.

## 6. Conclusão

Os testes verificam comportamentos específicos do catálogo, enquanto o JAR e os containers oferecem duas maneiras de reproduzir a execução. O PostgreSQL fica configurável por ambiente e retém seus dados em um volume. Os logs e a checagem de saúde ajudam a acompanhar a aplicação, e as verificações do CRUD demonstram a integração entre as camadas e o banco.

## 7. Evidências de execução

Consulte o [registro das verificações](evidencias.md) para os resultados do build, do JAR, dos containers e do Actuator. As seções de pesquisa descrevem os conceitos. O registro apresenta os comandos e resultados observados durante a validação do projeto.

**Repositório GitHub** — [Catálogo de Jogos API](https://github.com/Everton-matias/catalogo-jogos-api).

## 8. Referências

Fontes consultadas em 8 de dezembro de 2026.

- [JUnit User Guide][junit] — equipe JUnit.
- [Mockito][mockito] — equipe Mockito.
- [Testing Spring Boot Applications][spring-test] — equipe Spring.
- [Introduction to the Build Lifecycle][maven] — Apache Maven Project.
- [Spring Boot Maven Plugin][spring-maven] — equipe Spring.
- [Externalized Configuration][spring-config] — equipe Spring.
- [Profiles][spring-profiles] — equipe Spring.
- [Logging][spring-logs] — equipe Spring.
- [Endpoints][actuator] — equipe Spring.
- [Dockerfile reference][dockerfile] — Docker.
- [Networking in Compose][compose-network] — Docker.
- [Control startup and shutdown order in Compose][compose-start] — Docker.
- [Volumes][volumes] — Docker.

[junit]: https://docs.junit.org/current/user-guide/
[mockito]: https://site.mockito.org/
[spring-test]: https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
[maven]: https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
[spring-maven]: https://docs.spring.io/spring-boot/4.0/maven-plugin/index.html
[spring-config]: https://docs.spring.io/spring-boot/4.0/reference/features/external-config.html
[spring-profiles]: https://docs.spring.io/spring-boot/4.0/reference/features/profiles.html
[spring-logs]: https://docs.spring.io/spring-boot/4.0/reference/features/logging.html
[actuator]: https://docs.spring.io/spring-boot/4.0/reference/actuator/endpoints.html
[dockerfile]: https://docs.docker.com/reference/dockerfile/
[compose-network]: https://docs.docker.com/compose/how-tos/networking/
[compose-start]: https://docs.docker.com/compose/how-tos/startup-order/
[volumes]: https://docs.docker.com/engine/storage/volumes/
