# Multi-stage build
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy pom.xml and Maven wrapper
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Production stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Create a non-root user
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the jar file from builder stage
COPY --from=builder /app/target/airline-management-system-1.0.0.jar /app/app.jar

# Change ownership
RUN chown spring:spring app.jar

# ...existing code...

# Switch to non-root user
USER spring

# Expose port
EXPOSE 8080


# Run the application
CMD ["java", "-jar", "/app/app.jar"]
