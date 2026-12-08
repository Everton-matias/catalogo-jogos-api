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
