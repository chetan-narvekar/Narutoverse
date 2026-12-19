
# Stage 1: Build
FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace

COPY . .

RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /workspace/target/*.jar app.jar

USER 10001:10001

EXPOSE 8888

ENTRYPOINT ["java", "-jar", "app.jar"]
