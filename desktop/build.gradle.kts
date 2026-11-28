import java.net.URI
import java.util.zip.ZipInputStream

plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
}

group = "com.melo.desktop"
version = "0.1.0"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.components.resources)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")

    // Audio tags + native mpv backend (same approach used upstream, written here from scratch)
    implementation("net.jthink:jaudiotagger:3.0.1")
    implementation("net.java.dev.jna:jna:5.16.0")
}

// Official libmpv (LGPL) is downloaded on demand so no 126 MB binary lives in Git.
val mpvDir = layout.buildDirectory.dir("native/mpv")
val mpvDll = mpvDir.map { it.file("libmpv-2.dll") }

val downloadMpv by tasks.registering {
    outputs.file(mpvDll)
    doLast {
        val dll = mpvDll.get().asFile
        if (dll.exists()) return@doLast
        dll.parentFile.mkdirs()
        val zip = File(layout.buildDirectory.get().asFile, "tmp/mpv-lgpl.zip")
        zip.parentFile.mkdirs()
        val url = "https://github.com/mpv-player/mpv/releases/download/v0.42.0/" +
            "libmpv-v0.42.0-x86_64-w64-mingw32-lgpl.zip"
        URI(url).toURL().openStream().use { input ->
            zip.outputStream().use { output -> input.copyTo(output) }
        }
        ZipInputStream(zip.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == "libmpv-2.dll") {
                    dll.outputStream().use { output -> zis.copyTo(output) }
                    break
                }
                entry = zis.nextEntry
            }
        }
        check(dll.exists()) { "No se pudo extraer libmpv-2.dll del release oficial" }
    }
}

compose.desktop {
    application {
        mainClass = "com.melo.desktop.MeloAppKt"

        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg
            )
            packageName = "Melo"
            packageVersion = "0.1.0"
            description = "Melo — tu música, tu Melo. Reproductor local."
            vendor = "Angel"
            licenseFile.set(project.file("src/main/composeResources/font/OFL_Nunito.txt"))
        }
    }
}

tasks.matching { it.name == "run" }.configureEach {
    dependsOn(downloadMpv)
    if (this is org.gradle.api.tasks.JavaExec) {
        systemProperty("jna.library.path", mpvDir.get().asFile.absolutePath)
    }
}

kotlin {
    jvmToolchain(21)
}
