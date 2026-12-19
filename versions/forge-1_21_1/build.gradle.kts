plugins {
    id("net.minecraftforge.gradle") version "7.0.42"
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/forge/src/main/java"),
            rootProject.file("shared/forge_1_21_1/src/main/java"),
            rootProject.file("shared/v1_21_1/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/forge/src/main/resources"),
            rootProject.file("shared/v1_21_1/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
}

tasks.jar {
    manifest {
        attributes(
            "MixinConfigs" to "smootherfont.v1_21_1.mixins.json,smootherfont.v26_x.mixins.json,smootherfont.v26_2.mixins.json,smootherfont.v26_3.mixins.json"
        )
    }
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${property("mc_1_21_1_forge")}"))
    compileOnly("org.spongepowered:mixin:${property("mixin_version")}")
    implementation(project(":core"))
}
