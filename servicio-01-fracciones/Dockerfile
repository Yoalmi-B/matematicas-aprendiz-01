# Etapa 1: compilar la aplicación con Java 21 y Maven
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Etapa 2: ejecutar el JAR con una imagen ligera de Java 21
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/servicio-01-fracciones-1.0.0.jar app.jar

EXPOSE 8080

# Render proporciona PORT; localmente se usa 8080 por defecto.
ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]