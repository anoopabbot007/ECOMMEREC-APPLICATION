-# Use Eclipse Temurin JDK 21 as base
FROM eclipse-temurin:21-jre-alpine

# Set working directory
WORKDIR /app

# Copy the built JAR file (adjust name per service)
COPY target/*.jar app.jar

# Expose the service port (each service will use its own port)
EXPOSE ${PORT}

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]