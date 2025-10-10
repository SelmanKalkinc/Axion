# --- STAGE 1: BUILDER ---
# Using an image containing Gradle and JDK. This stage only builds the JAR file.
FROM gradle:8.4.0-jdk17-alpine AS builder

# Working directory of the container
WORKDIR /app

# Copy top-level Gradle configuration files
# This is necessary for dependency resolution.
# We assume build.gradle.kts and settings.gradle.kts are in the repository root.
# NOTE: The root path (./) here refers to the root of the Railway build context (your repo root).
COPY build.gradle.kts settings.gradle.kts /app/

# Copy sub-project code (only user-service and its dependency, the common module)
# These paths are relative to the repository root.
COPY user-service /app/user-service
COPY common /app/common

# Build the user-service and create the JAR file
# This command runs on Railway to create the JAR under build/libs.
RUN gradle clean build -x test --no-daemon

# *** CRITICAL FIX: Centralize and rename the JAR for reliable copying ***
# 1. Create a known output directory inside the builder stage.
RUN mkdir -p /app/build_output

# 2. DEBUG: List files to ensure the JAR was actually created.
RUN ls -al /app/user-service/build/libs/

# 3. Move and rename the non-deterministic JAR file (e.g., user-service-0.0.1-SNAPSHOT.jar)
#    to a simple, fixed name (service.jar) in the new output directory.
RUN sh -c "ls /app/user-service/build/libs/ | grep -v plain | xargs -I {} mv /app/user-service/build/libs/{} /app/build_output/service.jar"

# --- STAGE 2: RUNNER ---
# Using a smaller JRE (Java Runtime Environment) image just to run the application.
FROM eclipse-temurin:17-jre-alpine

# Working directory
WORKDIR /app

# Copy the compiled JAR file from the Builder stage
# Copying the output of :user-service:bootJar here.
COPY --from=builder /app/build_output/service.jar app.jar

# Port where the application will run
EXPOSE 8080

# Start the application
ENTRYPOINT ["java","-jar","/app/app.jar"]
