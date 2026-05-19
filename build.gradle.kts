plugins {
    java
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 25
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
    implementation("at.yawk.lz4:lz4-java:1.10.1")
    implementation("com.azure:azure-json:1.4.0")
    implementation("com.github.oshi:oshi-core:6.9.0")
    implementation("com.google.code.gson:gson:2.14.0")
    implementation("com.google.guava:failureaccess:1.0.3")
    implementation("com.google.guava:guava:33.6.0-jre")
    implementation("com.ibm.icu:icu4j:78.3")
    implementation("com.microsoft.azure:msal4j:1.24.1")
    implementation("com.mojang:authlib:7.0.72")
    implementation("com.mojang:blocklist:1.0.10")
    implementation("com.mojang:brigadier:1.3.10")
    implementation("com.mojang:datafixerupper:10.0.21")
    implementation("com.mojang:jtracy:1.0.37")
    implementation("com.mojang:logging:1.7.12")
    implementation("com.mojang:patchy:2.2.10")
    implementation("com.mojang:text2speech:1.19.12")
    implementation("commons-codec:commons-codec:1.22.0")
    implementation("commons-io:commons-io:2.20.0")
    implementation("dev.onvoid.webrtc:webrtc-java:0.14.0")
    implementation("io.netty:netty-buffer:4.2.13.Final")
    implementation("io.netty:netty-codec-base:4.2.13.Final")
    implementation("io.netty:netty-codec-compression:4.2.13.Final")
    implementation("io.netty:netty-codec-http:4.2.13.Final")
    implementation("io.netty:netty-common:4.2.13.Final")
    implementation("io.netty:netty-handler:4.2.13.Final")
    implementation("io.netty:netty-resolver:4.2.13.Final")
    implementation("io.netty:netty-transport-classes-epoll:4.2.13.Final")
    implementation("io.netty:netty-transport-classes-kqueue:4.2.13.Final")
    implementation("io.netty:netty-transport-native-unix-common:4.2.13.Final")
    implementation("io.netty:netty-transport:4.2.13.Final")
    implementation("it.unimi.dsi:fastutil:8.5.18")
    implementation("net.java.dev.jna:jna-platform:5.17.0")
    implementation("net.java.dev.jna:jna:5.17.0")
    implementation("net.sf.jopt-simple:jopt-simple:5.0.4")
    implementation("org.apache.commons:commons-compress:1.28.0")
    implementation("org.apache.commons:commons-lang3:3.20.0")
    implementation("org.apache.logging.log4j:log4j-api:2.26.0")
    implementation("org.apache.logging.log4j:log4j-core:2.26.0")
    implementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.26.0")
    implementation("org.jcraft:jorbis:0.0.17")
    implementation("org.joml:joml:1.10.8")
    implementation("org.jspecify:jspecify:1.0.0")
    implementation("org.lwjgl:lwjgl-freetype:3.4.1")
    implementation("org.lwjgl:lwjgl-glfw:3.4.1")
    implementation("org.lwjgl:lwjgl-jemalloc:3.4.1")
    implementation("org.lwjgl:lwjgl-openal:3.4.1")
    implementation("org.lwjgl:lwjgl-opengl:3.4.1")
    implementation("org.lwjgl:lwjgl-shaderc:3.4.1")
    implementation("org.lwjgl:lwjgl-spvc:3.4.1")
    implementation("org.lwjgl:lwjgl-stb:3.4.1")
    implementation("org.lwjgl:lwjgl-tinyfd:3.4.1")
    implementation("org.lwjgl:lwjgl-vma:3.4.1")
    implementation("org.lwjgl:lwjgl-vulkan:3.4.1")
    implementation("org.lwjgl:lwjgl:3.4.1")
    implementation("org.slf4j:slf4j-api:2.0.17")

    if (os_name == "osx") {
        implementation("ca.weblite:java-objc-bridge:1.1")
        implementation("com.mojang:jtracy:1.0.37:natives-macos")
        implementation("com.mojang:jtracy:1.0.37:natives-macos-arm64")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:macos-aarch64")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:macos-x86_64")
        implementation("io.netty:netty-transport-native-kqueue:4.2.13.Final:osx-aarch_64")
        implementation("io.netty:netty-transport-native-kqueue:4.2.13.Final:osx-x86_64")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl-vulkan:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl-vulkan:3.4.1:natives-macos-arm64")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-macos")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-macos-arm64")
    }

    if (os_name == "linux") {
        implementation("com.mojang:jtracy:1.0.37:natives-linux")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:linux-aarch32")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:linux-aarch64")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:linux-x86_64")
        implementation("io.netty:netty-transport-native-epoll:4.2.13.Final:linux-aarch_64")
        implementation("io.netty:netty-transport-native-epoll:4.2.13.Final:linux-x86_64")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-linux")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-linux")
    }

    if (os_name == "windows") {
        implementation("com.mojang:jtracy:1.0.37:natives-windows")
        implementation("dev.onvoid.webrtc:webrtc-java:0.14.0:windows-x86_64")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-freetype:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-glfw:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-jemalloc:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-openal:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-opengl:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-shaderc:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-spvc:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-stb:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-tinyfd:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl-vma:3.4.1:natives-windows-x86")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-windows")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-windows-arm64")
        implementation("org.lwjgl:lwjgl:3.4.1:natives-windows-x86")
    }
}
