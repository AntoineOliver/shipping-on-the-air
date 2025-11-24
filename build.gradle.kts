plugins {
    id("java")
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.3"
}

group = "org.example"
version = "1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {

    // ---- SPRING BASE ----
    implementation("org.springframework.boot:spring-boot-starter-web")            // REST API
    implementation("org.springframework.boot:spring-boot-starter")                // Core
    implementation("org.springframework.boot:spring-boot-starter-validation")     // @Valid etc.

    // ---- KAFKA ----
    implementation("org.springframework.kafka:spring-kafka")

    // ---- JSON ----
    implementation("com.fasterxml.jackson.core:jackson-databind")

    // ---- TESTS ----
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-core:5.12.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.12.0")

    // AssertJ
    testImplementation("org.assertj:assertj-core:3.25.3")
}

tasks.test {
    useJUnitPlatform()
}

sourceSets {
    named("main") {
        java.srcDirs("src/main/java")
        resources.srcDirs("src/main/resources")
    }
    named("test") {
        java.srcDirs("src/test/java")
        resources.srcDirs("src/test/resources")
    }
}
