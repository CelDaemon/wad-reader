plugins {
    id("application")
}

group = "net.voidgroup"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass = "net.voidgroup.wad.Main"
}

tasks.jar {
    manifest {
        attributes("Main-Class" to "net.voidgroup.wad.Main")
    }
}

dependencies {
    implementation("org.jspecify:jspecify:1.0.0")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}