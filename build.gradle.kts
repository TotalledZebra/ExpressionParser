plugins {
    id("java")
    id("maven-publish")
}

group = "io.github.totalledzebra"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("ch.obermuhlner:big-math:2.3.2")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            // Define your Maven coordinates here
            groupId = "io.github.totalledzebra"
            artifactId = "expression-parser" // <-- Your artifact ID goes here
            version = "1.0.0"
        }
    }
}