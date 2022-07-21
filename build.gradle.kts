plugins {
    java
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 17
}

repositories {
    maven("https://libraries.minecraft.net/") {
        name = "Minecraft Libraries"
    }
    mavenCentral()
}

val os_name = System.getProperty("os.name").lowercase().let {
    when {
        it.contains("win") -> "windows"
        it.contains("linux") -> "linux"
        it.contains("mac") -> "osx"
        else -> null
    }
}

dependencies {
    compileOnly("org.jetbrains:annotations:26.0.2")
    compileOnly("com.google.code.findbugs:jsr305:3.0.1")
    implementation("com.mojang:logging:1.0.0")
    implementation("com.mojang:blocklist:1.0.10")
    implementation("com.mojang:patchy:2.2.10")
    implementation("com.github.oshi:oshi-core:5.8.5")
    implementation("net.java.dev.jna:jna:5.10.0")
    implementation("net.java.dev.jna:jna-platform:5.10.0")
    implementation("org.slf4j:slf4j-api:1.8.0-beta4")
    implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.17.0")
    implementation("com.ibm.icu:icu4j:70.1")
    implementation("com.mojang:javabridge:1.2.24")
    implementation("net.sf.jopt-simple:jopt-simple:5.0.4")
    implementation("io.netty:netty-common:4.1.77.Final")
    implementation("io.netty:netty-buffer:4.1.77.Final")
    implementation("io.netty:netty-codec:4.1.77.Final")
    implementation("io.netty:netty-handler:4.1.77.Final")
    implementation("io.netty:netty-resolver:4.1.77.Final")
    implementation("io.netty:netty-transport:4.1.77.Final")
    implementation("io.netty:netty-transport-native-unix-common:4.1.77.Final")
    implementation("io.netty:netty-transport-classes-epoll:4.1.77.Final")
    implementation("com.google.guava:failureaccess:1.0.1")
    implementation("com.google.guava:guava:31.0.1-jre")
    implementation("org.apache.commons:commons-lang3:3.12.0")
    implementation("commons-io:commons-io:2.11.0")
    implementation("commons-codec:commons-codec:1.15")
    implementation("com.mojang:brigadier:1.0.18")
    implementation("com.mojang:datafixerupper:5.0.28")
    implementation("com.google.code.gson:gson:2.8.9")
    implementation("com.mojang:authlib:3.11.49")
    implementation("org.apache.commons:commons-compress:1.21")
    implementation("org.apache.httpcomponents:httpclient:4.5.13")
    implementation("commons-logging:commons-logging:1.2")
    implementation("org.apache.httpcomponents:httpcore:4.4.14")
    implementation("it.unimi.dsi:fastutil:8.5.6")
    implementation("org.apache.logging.log4j:log4j-api:2.17.0")
    implementation("org.apache.logging.log4j:log4j-core:2.17.0")
    implementation("org.lwjgl:lwjgl:3.3.1")
    implementation("org.lwjgl:lwjgl-jemalloc:3.3.1")
    implementation("org.lwjgl:lwjgl-openal:3.3.1")
    implementation("org.lwjgl:lwjgl-opengl:3.3.1")
    implementation("org.lwjgl:lwjgl-glfw:3.3.1")
    implementation("org.lwjgl:lwjgl-stb:3.3.1")
    implementation("org.lwjgl:lwjgl-tinyfd:3.3.1")
    implementation("com.mojang:text2speech:1.16.7")

    if (os_name == "linux") {
        implementation("io.netty:netty-transport-native-epoll:4.1.77.Final:linux-x86_64")
        implementation("io.netty:netty-transport-native-epoll:4.1.77.Final:linux-aarch_64")
        implementation("org.lwjgl:lwjgl:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-linux")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-linux")
    }

    if (os_name == "windows") {
        implementation("org.lwjgl:lwjgl:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-windows")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl:3.3.1:natives-windows-arm64")
    }

    if (os_name == "osx") {
        implementation("org.lwjgl:lwjgl:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-jemalloc:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-openal:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-opengl:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-glfw:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-stb:3.3.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-macos")
        implementation("org.lwjgl:lwjgl-tinyfd:3.3.1:natives-macos-arm64")
        implementation("ca.weblite:java-objc-bridge:1.1")
    }
}
