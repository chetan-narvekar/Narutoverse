# Stage 1: Build the Spring Boot application
FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace

# Copy the complete Maven project
COPY . .

# Handle Windows line endings and execute Maven wrapper
RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the executable Spring Boot JAR
COPY --from=build /workspace/target/*.jar app.jar

# Run as a non-root user
USER 10001:10001

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]