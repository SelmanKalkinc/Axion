# --- STAGE 1: BUILDER ---
# Using an image containing Gradle and JDK to build the application.
FROM gradle:8.4.0-jdk17-alpine AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy top-level Gradle configuration files from the repository root.
# This is crucial for Gradle to resolve all multi-module dependencies (including :common).
COPY build.gradle.kts settings.gradle.kts /app/

# Copy sub-project code: the service module and its dependency (common).
COPY organization-service /app/organization-service
COPY common /app/common

# Build the organization-service and create the executable JAR file.
# We use the full project path for reliable building.
RUN gradle clean build -x test --no-daemon

# *** CRITICAL FIX: Centralize and rename the JAR for reliable copying ***
# 1. Create a known output directory inside the builder stage.
RUN mkdir -p /app/build_output

# 2. DEBUG: List files to ensure the JAR was actually created.
RUN ls -al /app/organization-service/build/libs/

# 3. Move and rename the non-deterministic JAR file (e.g., organization-service-0.0.1-SNAPSHOT.jar)
#    to a simple, fixed name (service.jar) in the new output directory.
RUN sh -c "ls /app/organization-service/build/libs/ | grep -v plain | xargs -I {} mv /app/organization-service/build/libs/{} /app/build_output/service.jar"

# --- STAGE 2: RUNNER ---
# Use a minimal JRE (Java Runtime Environment) image to run the application,
# resulting in a much smaller and more secure final image.
FROM eclipse-temurin:17-jre-alpine

# Set the working directory
WORKDIR /app

# Copy the compiled JAR file from the Builder stage to the Runner stage.
COPY --from=builder /app/build_output/service.jar app.jar

# Port where the application will run (as defined in your docker-compose: 8082)
EXPOSE 8082

# Start the application
ENTRYPOINT ["java","-jar","/app/app.jar"]
