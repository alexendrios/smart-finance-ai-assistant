# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Cache das dependências: copia só o pom.xml primeiro
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Agora copia o código-fonte e builda
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S smartfinance && adduser -S smartfinance -G smartfinance
USER smartfinance

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
