plugins {
    java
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
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    // ---- KAFKA ----
    implementation("org.springframework.kafka:spring-kafka")

    // ---- JSON ----
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")


    // ---- TESTS ----
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-core:5.12.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.12.0")
    testImplementation("org.assertj:assertj-core:3.25.3")
}

// -------------------------------------------
//  IMPORTANT : désactive bootJar car monorepo
// -------------------------------------------
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    enabled = false
}

// Active le jar classique
tasks.named<Jar>("jar") {
    enabled = true
}

// Désactive la détection automatique de main
tasks.named("resolveMainClassName") {
    enabled = false
}

// -------------------------------------------
//  TÂCHES bootRun pour chaque microservice
// -------------------------------------------
tasks.register<org.springframework.boot.gradle.tasks.run.BootRun>("bootRunDelivery") {
    group = "application"
    mainClass.set("distributed_sota.delivery_service.infrastructure.DeliveryServiceMain")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<org.springframework.boot.gradle.tasks.run.BootRun>("bootRunPayment") {
    group = "application"
    mainClass.set("distributed_sota.payment_service.infrastructure.PaymentServiceMain")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<org.springframework.boot.gradle.tasks.run.BootRun>("bootRunDroneFleet") {
    group = "application"
    mainClass.set("distributed_sota.dronefleet_service.infrastructure.DroneServiceMain")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<org.springframework.boot.gradle.tasks.run.BootRun>("bootRunNotification") {
    group = "application"
    mainClass.set("distributed_sota.notification_service.infrastructure.NotificationServiceMain")
    classpath = sourceSets["main"].runtimeClasspath
}

tasks.register<org.springframework.boot.gradle.tasks.run.BootRun>("bootRunUser") {
    group = "application"
    mainClass.set("distributed_sota.user_service.infrastructure.UserServiceMain")
    classpath = sourceSets["main"].runtimeClasspath
}

// -------------------------------------------
//  Tâche générique runService (optionnelle)
// -------------------------------------------
tasks.register<JavaExec>("runService") {
    group = "application"
    description = "Run a microservice by specifying main class with -PmainClass"
    mainClass.set(findProperty("mainClass")?.toString() ?: "")
    classpath = sourceSets["main"].runtimeClasspath
}

// -------------------------------------------
//  TESTS
// -------------------------------------------
tasks.test {
    useJUnitPlatform()
}

// -------------------------------------------
//  SOURCE SETS
// -------------------------------------------
sourceSets {
    val main by getting {
        java.srcDirs("src/main/java")
        resources.srcDirs("src/main/resources")
    }
    val test by getting {
        java.srcDirs("src/test/java")
        resources.srcDirs("src/test/resources")
    }
}

// -------------------------------------------
//  COPIES
// -------------------------------------------
tasks.withType<Copy> {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}
