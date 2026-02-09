FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /workspace
COPY . .
RUN mvn -q -pl config-server -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /workspace/config-server/target/config-server-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

