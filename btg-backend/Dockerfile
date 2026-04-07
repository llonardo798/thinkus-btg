# Stage 1: Build
FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/btg-backend-0.0.1-SNAPSHOT.jar app.jar

# Puerto de la aplicacion
EXPOSE 8080

# Variables de entorno por defecto
ENV DB_NAME=btg_data.db
ENV DB_USER=btg_user
ENV DB_PASSWORD=btg_password

# Comando de ejecucion
ENTRYPOINT ["java", "-jar", "app.jar"]
