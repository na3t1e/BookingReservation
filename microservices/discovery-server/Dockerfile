FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /workspace
COPY . .
RUN mvn -q -pl discovery-server -am clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /workspace/discovery-server/target/discovery-server-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

