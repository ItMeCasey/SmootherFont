plugins {
    id("net.neoforged.moddev") version "2.0.150"
}

neoForge {
    version = property("mc_26_1_2_neoforge") as String

    runs {
        create("client") {
            client()
            val capDir = System.getProperty("smootherfont.captureDir")
            if (capDir != null) {
                systemProperty("smootherfont.captureDir", capDir)
            }
            programArguments.addAll("--width", "1280", "--height", "720")
        }
    }

    mods {
        create("smootherfont") {
            sourceSet(sourceSets.main.get())
        }
    }
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/neoforge/src/main/java"),
            rootProject.file("shared/v26_x/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/neoforge/src/main/resources"),
            rootProject.file("shared/v26_x/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("logoProperty", "iconFile")
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(
            "version" to project.version,
            "logoProperty" to "iconFile"
        )
    }
}

dependencies {
    implementation(project(":core"))
}
