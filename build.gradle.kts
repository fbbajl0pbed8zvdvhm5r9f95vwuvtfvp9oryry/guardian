plugins {
    java
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 8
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
    implementation("com.mojang:netty:1.8.8")
    implementation("oshi-project:oshi-core:1.1")
    implementation("net.java.dev.jna:jna:3.4.0")
    implementation("net.java.dev.jna:platform:3.4.0")
    implementation("com.ibm.icu:icu4j-core-mojang:51.2")
    implementation("net.sf.jopt-simple:jopt-simple:4.6")
    implementation("com.paulscode:codecjorbis:20101023")
    implementation("com.paulscode:codecwav:20101023")
    implementation("com.paulscode:libraryjavasound:20101123")
    implementation("com.paulscode:librarylwjglopenal:20100824")
    implementation("com.paulscode:soundsystem:20120107")
    implementation("io.netty:netty-all:4.0.23.Final")
    implementation("com.google.guava:guava:17.0")
    implementation("org.apache.commons:commons-lang3:3.3.2")
    implementation("commons-io:commons-io:2.4")
    implementation("commons-codec:commons-codec:1.9")
    implementation("net.java.jinput:jinput:2.0.5")
    implementation("net.java.jutils:jutils:1.0.0")
    implementation("com.google.code.gson:gson:2.2.4")
    implementation("com.mojang:authlib:1.5.17")
    implementation("com.mojang:realms:1.7.8-pre3")
    implementation("org.apache.commons:commons-compress:1.8.1")
    implementation("org.apache.httpcomponents:httpclient:4.3.3")
    implementation("commons-logging:commons-logging:1.1.3")
    implementation("org.apache.httpcomponents:httpcore:4.3.2")
    implementation("org.apache.logging.log4j:log4j-api:2.0-beta9")
    implementation("org.apache.logging.log4j:log4j-core:2.0-beta9")
    implementation("net.java.jinput:jinput-platform:2.0.5")
    implementation("tv.twitch:twitch:6.5")

    if (os_name != "osx") {
        implementation("org.lwjgl.lwjgl:lwjgl:2.9.4-nightly-20150209")
        implementation("org.lwjgl.lwjgl:lwjgl_util:2.9.4-nightly-20150209")
        implementation("org.lwjgl.lwjgl:lwjgl-platform:2.9.4-nightly-20150209")
    }

    if (os_name == "osx") {
        implementation("org.lwjgl.lwjgl:lwjgl:2.9.2-nightly-20140822")
        implementation("org.lwjgl.lwjgl:lwjgl_util:2.9.2-nightly-20140822")
        implementation("org.lwjgl.lwjgl:lwjgl-platform:2.9.2-nightly-20140822")
    }

    if (os_name != "linux") {
        implementation("tv.twitch:twitch-platform:6.5")
    }

    if (os_name == "windows") {
        implementation("tv.twitch:twitch-external-platform:4.5")
    }
}
