plugins {
				java
				id("org.springframework.boot") version "3.4.3"
				id("io.spring.dependency-management") version "1.1.7"
}

group = "org"
version = "0.0.1-SNAPSHOT"
description = "ewaapp"

java {
				toolchain {
								languageVersion = JavaLanguageVersion.of(21)
				}
}

configurations {
				compileOnly {
								extendsFrom(configurations.annotationProcessor.get())
				}
}

repositories {
				mavenCentral()
}

dependencies {
				implementation("org.springframework.boot:spring-boot-starter-web")
				implementation("org.springframework.boot:spring-boot-starter-data-jpa")
				implementation("org.springframework.boot:spring-boot-starter-validation")
				implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")
				//implementation("org.liquibase:liquibase-core")
				implementation("org.mapstruct:mapstruct:1.5.5.Final")
				implementation("com.opencsv:opencsv:5.8")
				compileOnly("org.projectlombok:lombok")
				//developmentOnly("org.springframework.boot:spring-boot-docker-compose")
				runtimeOnly("org.postgresql:postgresql")
				annotationProcessor("org.projectlombok:lombok")
				annotationProcessor("org.mapstruct:mapstruct-processor:1.5.5.Final")
				annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
				annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
				testImplementation("org.springframework.boot:spring-boot-starter-test")
				testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
useJUnitPlatform()
				enableAssertions = true
				this.failOnNoDiscoveredTests = false
}
