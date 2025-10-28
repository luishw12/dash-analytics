FROM openjdk:21-jdk-slim

WORKDIR /app

# Copiar o arquivo pom.xml
COPY pom.xml .

# Copiar os arquivos de dependências (se existirem)
COPY mvnw .
COPY .mvn .mvn

# Dar permissão de execução para o mvnw
RUN chmod +x mvnw

# Baixar as dependências
RUN ./mvnw dependency:go-offline -B

# Copiar o código fonte
COPY src src

# Compilar a aplicação
RUN ./mvnw clean package -DskipTests

# Expor a porta
EXPOSE 8080

# Comando para executar a aplicação
CMD ["java", "-jar", "target/dash-analitics-0.0.1-SNAPSHOT.jar"]


