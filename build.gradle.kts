plugins {
    id("java")
}

group = "me.internalizable.fnaf"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(files("libs/HytaleServer.jar"))
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from("src/main/resources") {
        include("manifest.json")
    }
    // Bundle all dependencies (fat JAR)
    from(configurations.runtimeClasspath.get().filter { it.name.endsWith(".jar") && !it.name.contains("HytaleServer") }.map { zipTree(it) })
}

tasks.test {
    useJUnitPlatform()
}
