dependencies {
    val lwjglVersion = property("lwjgl_version") as String
    val gsonVersion = property("gson_version") as String
    val slf4jVersion = property("slf4j_version") as String
    val junitVersion = property("junit_version") as String

    compileOnly("org.lwjgl:lwjgl:$lwjglVersion")
    compileOnly("org.lwjgl:lwjgl-stb:$lwjglVersion")
    compileOnly("com.google.code.gson:gson:$gsonVersion")
    compileOnly("org.slf4j:slf4j-api:$slf4jVersion")

    testImplementation("org.junit.jupiter:junit-jupiter:$junitVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.lwjgl:lwjgl:$lwjglVersion")
    testImplementation("org.lwjgl:lwjgl-stb:$lwjglVersion")
    testRuntimeOnly("org.lwjgl:lwjgl:$lwjglVersion:natives-windows")
    testRuntimeOnly("org.lwjgl:lwjgl-stb:$lwjglVersion:natives-windows")
    testRuntimeOnly("org.lwjgl:lwjgl:$lwjglVersion:natives-linux")
    testRuntimeOnly("org.lwjgl:lwjgl-stb:$lwjglVersion:natives-linux")
    testRuntimeOnly("org.lwjgl:lwjgl:$lwjglVersion:natives-macos")
    testRuntimeOnly("org.lwjgl:lwjgl-stb:$lwjglVersion:natives-macos")
    testImplementation("com.google.code.gson:gson:$gsonVersion")
    testImplementation("org.slf4j:slf4j-api:$slf4jVersion")
    testRuntimeOnly("org.slf4j:slf4j-simple:$slf4jVersion")
}

tasks.test {
    useJUnitPlatform()
}
