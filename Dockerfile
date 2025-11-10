# ---------- BUILD ----------
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Кешируем зависимости
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Копируем исходники и собираем
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- RUN ----------
FROM eclipse-temurin:21-jdk-jammy
VOLUME /tmp
COPY --from=builder /app/target/book-reservation-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]