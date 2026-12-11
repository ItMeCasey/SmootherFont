plugins {
    id("net.fabricmc.fabric-loom") version "1.15.5"
}

repositories {
    maven {
        url = uri("https://libraries.minecraft.net/")
        metadataSources {
            mavenPom()
            artifact()
        }
    }
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/fabric/src/main/java"),
            rootProject.file("shared/v26_2/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/fabric/src/main/resources"),
            rootProject.file("shared/v26_2/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

configurations.configureEach {
    exclude(group = "org.lwjgl", module = "lwjgl-freetype")
}

dependencies {
    minecraft("com.mojang:minecraft:26.2")
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("mc_26_2_fabric_api")}")
    implementation(project(":core"))
}
