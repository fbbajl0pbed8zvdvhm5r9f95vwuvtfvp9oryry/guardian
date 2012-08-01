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
    implementation("net.minecraft:launchwrapper:1.5")
    implementation("net.sf.jopt-simple:jopt-simple:4.5")
    implementation("org.ow2.asm:asm-all:4.1")
    implementation("net.java.jinput:jinput:2.0.5")
    implementation("net.java.jutils:jutils:1.0.0")
    implementation("net.java.jinput:jinput-platform:2.0.5")

    if (os_name != "osx") {
        implementation("org.lwjgl.lwjgl:lwjgl:2.9.0")
        implementation("org.lwjgl.lwjgl:lwjgl_util:2.9.0")
        implementation("org.lwjgl.lwjgl:lwjgl-platform:2.9.0")
    }

    if (os_name == "osx") {
        implementation("org.lwjgl.lwjgl:lwjgl:2.9.1-nightly-20130708-debug3")
        implementation("org.lwjgl.lwjgl:lwjgl_util:2.9.1-nightly-20130708-debug3")
        implementation("org.lwjgl.lwjgl:lwjgl-platform:2.9.1-nightly-20130708-debug3")
    }
}
