plugins {
    // Spring Boot plugin for easy bootstrapping
    id("org.springframework.boot")
    // Dependency management plugin
    id("io.spring.dependency-management")
    // Java plugin
    java
}

dependencies {
    // --- Project modules ---
    implementation(project(":common"))

    // --- Spring Boot Starters ---
    implementation("org.springframework.boot:spring-boot-starter-web")        // REST API support
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")   // JPA/Hibernate
    implementation("org.springframework.boot:spring-boot-starter-actuator")   // Health checks and metrics
    implementation("org.springframework.boot:spring-boot-starter-validation")// Bean validation
    implementation("org.springframework.boot:spring-boot-starter-security")  // Spring Security

    // --- Database ---
    implementation("org.postgresql:postgresql") // PostgreSQL driver
    testImplementation("com.h2database:h2")    // In-memory DB for testing
    implementation("org.flywaydb:flyway-core")  // Flyway for DB migrations
    implementation("org.flywaydb:flyway-database-postgresql")

    // --- Kafka ---
    implementation("org.springframework.kafka:spring-kafka") // Kafka integration

    // --- OpenAPI / Swagger ---
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0") // API documentation UI

    // --- JWT ---
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")        // JWT API
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.11.5")          // JWT implementation
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.11.5")       // JWT JSON parser

    // --- Servlet API ---
    implementation("jakarta.servlet:jakarta.servlet-api:6.0.0") // Servlet API for web apps

    // --- Lombok ---
    implementation("org.projectlombok:lombok")       // Reduce boilerplate code
    annotationProcessor("org.projectlombok:lombok") // Lombok annotation processing

    // --- Testing ---
    testImplementation("org.springframework.boot:spring-boot-starter-test") // Spring Boot test utilities

}

tasks.withType<Test> {
    // Use JUnit 5
    useJUnitPlatform()
}
