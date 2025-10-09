plugins {
    // Spring Boot plugin
    id("org.springframework.boot")
    // Dependency management plugin
    id("io.spring.dependency-management")
    // Java plugin
    java
}

dependencies {
    // Common module
    implementation(project(":common"))

    // Spring Boot starters
    implementation("org.springframework.boot:spring-boot-starter-web")      // REST API support
    implementation("org.springframework.boot:spring-boot-starter-data-jpa") // JPA/Hibernate
    implementation("org.springframework.boot:spring-boot-starter-actuator") // Actuator for health checks
    implementation("org.springframework.boot:spring-boot-starter-validation") // Bean validation
    implementation("org.springframework.boot:spring-boot-starter-security") // Spring Security

    // Database drivers
    implementation("org.postgresql:postgresql") // PostgreSQL
    testImplementation("com.h2database:h2")     // H2 for in-memory tests
    implementation("org.flywaydb:flyway-core")  // Flyway for DB migrations
    implementation("org.flywaydb:flyway-database-postgresql")

    // Lombok for boilerplate code
    implementation("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // OpenAPI / Swagger for API documentation
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0")

    // JWT dependencies
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.11.5")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.11.5")

    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<Test> {
    // Use JUnit 5 platform
    useJUnitPlatform()
}
