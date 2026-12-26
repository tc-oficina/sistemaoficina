plugins {
	kotlin("jvm") version "2.4.21"
	kotlin("plugin.spring") version "2.4.21"
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "2.4.21"
	jacoco
}

group = "com.grupo54"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-liquibase")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1")
	implementation("tools.jackson.module:jackson-module-kotlin")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-liquibase-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("io.mockk:mockk:1.14.5")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-postgresql")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

tasks.named<Test>("test") {
	useJUnitPlatform {
		excludeTags("integration")
	}
}

tasks.register<Test>("integrationTest") {
	description = "Executa os testes de integração."
	group = "verification"
	testClassesDirs = sourceSets["test"].output.classesDirs
	classpath = sourceSets["test"].runtimeClasspath
	useJUnitPlatform {
		includeTags("integration")
	}
	shouldRunAfter(tasks.named("test"))
}

jacoco {
	toolVersion = "0.8.14"
}

// Classes sem lógica de negócio que não entram no cálculo de cobertura.
val jacocoExclusions = listOf(
	"**/SistemaoficinaApplication*",
	"**/application/dto/**",
	"**/web/dto/**",
	"**/infrastructure/persistence/entity/**",
)

val jacocoExecutionData = files(
	layout.buildDirectory.file("jacoco/test.exec"),
	layout.buildDirectory.file("jacoco/integrationTest.exec"),
).filter { it.exists() }

// Relatório de cobertura combinando testes unitários e de integração (os que tiverem rodado).
tasks.named<JacocoReport>("jacocoTestReport") {
	mustRunAfter(tasks.named("test"), tasks.named("integrationTest"))
	executionData.setFrom(jacocoExecutionData)
	classDirectories.setFrom(
		sourceSets["main"].output.classesDirs.map { fileTree(it) { exclude(jacocoExclusions) } }
	)
	reports {
		xml.required = true
		html.required = true
	}
}

// Exige cobertura mínima de 80% (requisito do Tech Challenge). Rode com `./gradlew jacocoTestCoverageVerification`.
tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
	dependsOn(tasks.named("test"), tasks.named("integrationTest"))
	executionData.setFrom(jacocoExecutionData)
	classDirectories.setFrom(
		sourceSets["main"].output.classesDirs.map { fileTree(it) { exclude(jacocoExclusions) } }
	)
	violationRules {
		rule {
			limit {
				minimum = "0.80".toBigDecimal()
			}
		}
	}
}
