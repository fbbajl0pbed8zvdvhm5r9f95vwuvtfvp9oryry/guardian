plugins {
    java
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_16
    targetCompatibility = JavaVersion.VERSION_16
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 16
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
    implementation("com.mojang:blocklist:1.0.5")
    implementation("com.mojang:patchy:2.1.6")
    implementation("com.github.oshi:oshi-core:5.7.4")
    implementation("net.java.dev.jna:jna:5.8.0")
    implementation("net.java.dev.jna:jna-platform:5.8.0")
    implementation("org.slf4j:slf4j-api:1.8.0-beta4")
    implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.14.1")
    implementation("com.ibm.icu:icu4j:66.1")
    implementation("com.mojang:javabridge:1.1.23")
    implementation("net.sf.jopt-simple:jopt-simple:5.0.3")
    implementation("io.netty:netty-all:4.1.25.Final")
    implementation("com.google.guava:guava:21.0")
    implementation("org.apache.commons:commons-lang3:3.5")
    implementation("commons-io:commons-io:2.5")
    implementation("commons-codec:commons-codec:1.10")
    implementation("net.java.jinput:jinput:2.0.5")
    implementation("net.java.jutils:jutils:1.0.0")
    implementation("com.mojang:brigadier:1.0.18")
    implementation("com.mojang:datafixerupper:4.0.26")
    implementation("com.google.code.gson:gson:2.8.0")
    implementation("com.mojang:authlib:2.3.31")
    implementation("org.apache.commons:commons-compress:1.8.1")
    implementation("org.apache.httpcomponents:httpclient:4.3.3")
    implementation("commons-logging:commons-logging:1.1.3")
    implementation("org.apache.httpcomponents:httpcore:4.3.2")
    implementation("it.unimi.dsi:fastutil:8.2.1")
    implementation("org.apache.logging.log4j:log4j-api:2.14.1")
    implementation("org.apache.logging.log4j:log4j-core:2.14.1")
    implementation("com.mojang:text2speech:1.11.3")

    if (os_name == "osx") {
        implementation("org.lwjgl:lwjgl:3.2.1")
        implementation("org.lwjgl:lwjgl-jemalloc:3.2.1")
        implementation("org.lwjgl:lwjgl-openal:3.2.1")
        implementation("org.lwjgl:lwjgl-opengl:3.2.1")
        implementation("org.lwjgl:lwjgl-glfw:3.2.1")
        implementation("org.lwjgl:lwjgl-stb:3.2.1")
        implementation("org.lwjgl:lwjgl-tinyfd:3.2.1")
        implementation("ca.weblite:java-objc-bridge:1.0.0")
    }

    if (os_name != "osx") {
        implementation("org.lwjgl:lwjgl:3.2.2")
        implementation("org.lwjgl:lwjgl-jemalloc:3.2.2")
        implementation("org.lwjgl:lwjgl-openal:3.2.2")
        implementation("org.lwjgl:lwjgl-opengl:3.2.2")
        implementation("org.lwjgl:lwjgl-glfw:3.2.2")
        implementation("org.lwjgl:lwjgl-stb:3.2.2")
        implementation("org.lwjgl:lwjgl-tinyfd:3.2.2")
    }
}
