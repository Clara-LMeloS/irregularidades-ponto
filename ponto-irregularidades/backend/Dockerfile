# Etapa 1: compila o projeto. Os testes rodam fora do Docker (mvnw test).
# Usa a imagem oficial do Maven (mesma versão do mvnw), que já vem com tudo para compilar.
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
# Baixa as dependências numa camada separada: só refaz quando o pom.xml muda
RUN mvn -B -q dependency:go-offline
COPY src/ src/
RUN mvn -B -q package -DskipTests && cp target/ponto-*.jar app.jar

# Etapa 2: só o necessário para rodar
FROM eclipse-temurin:21-jre
WORKDIR /app
# Usuário sem privilégios. A pasta data guarda o banco H2 e vira um volume.
RUN useradd --system ponto && mkdir data && chown ponto data
COPY --from=build /build/app.jar app.jar
USER ponto
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
