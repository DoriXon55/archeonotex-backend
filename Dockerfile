FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

COPY gradlew .
COPY gradle gradle

COPY build.gradle* settings.gradle* gradle.properties* ./

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ./gradlew dependencies --no-daemon
COPY src src

RUN ./gradlew bootJar -x test --no-daemon


FROM eclipse-temurin:21-jre

LABEL authors="Dorian"
WORKDIR /app

RUN useradd --system --no-create-home archeonotex
COPY --from=builder /app/build/libs/*.jar app.jar
USER archeonotex
EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]