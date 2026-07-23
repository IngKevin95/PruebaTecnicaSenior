# Multi-stage build
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

ENV AI_API_KEY=${AI_API_KEY}
ENV JWT_SECRET=${JWT_SECRET}
ENV AI_TIMEOUT=10

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
