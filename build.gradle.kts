// build.gradle.kts

plugins {
    application
}

repositories {
    mavenCentral()
}

// This block tells Gradle to use a Java 21 toolchain to build the project.
// This ensures a consistent build environment.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Configure the main class to run
application {
    mainClass.set("org.example.Main")
}

// Configure the compiler to allow preview language features
tasks.withType<JavaCompile> {
    options.compilerArgs.add("--enable-preview")
}

// Configure the JVM for runtime tasks
tasks.withType<JavaExec> {
    // Pass runtime flags to enable preview features and open the required module
    jvmArgs("--enable-preview", "--add-opens=java.base/java.lang=ALL-UNNAMED")
}