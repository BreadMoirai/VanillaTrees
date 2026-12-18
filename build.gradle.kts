plugins {
    id("net.fabricmc.fabric-loom-remap")
    id("maven-publish")
}

version = "${property("mod.version")}+${sc.current.version}"
group = property("mod.group") as String

base.archivesName = property("mod.id") as String

val requiredJava = when {
    sc.current.parsed >= "26" -> 25
    sc.current.parsed >= "1.20.5" -> 21
    sc.current.parsed >= "1.18" -> 21
    sc.current.parsed >= "1.17" -> 21
    else -> 8
}
java.toolchain.languageVersion.set(JavaLanguageVersion.of(requiredJava))

repositories {
    maven("https://maven.gegy.dev") {
        name = "Gegy"
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.officialMojangMappings())

    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")

    testImplementation(sourceSets.main.get().output)
}

tasks {
    processResources {
        notCompatibleWithConfigurationCache("I don't know why...")
        inputs.property("version", project.property("mod.version"))
        inputs.property("minecraft", project.property("minecraft_version_range"))

        filesMatching("fabric.mod.json") {
            expand(
                mapOf(
                    "version" to project.property("mod.version"),
                    "minecraft" to project.property("minecraft_version_range")))
        }
    }

    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    // Builds the version into a shared folder in `build/libs/${mod version}/`
    register<Copy>("buildAndCollect") {
        group = "build"
        from(remapJar.map { it.archiveFile }, remapSourcesJar.map { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
        dependsOn("remapJar")
        dependsOn("remapSourcesJar")
    }
}

// When building old versions without switching first, transform _ in generated sources.
// Stonecutter generates sources from shared src/ (which may contain JDK 22+ unnamed _).
if (sc.current.parsed < "26") {
    val transformForBuild = tasks.register("transformUnnamedVarsForBuild") {
        group = "stonecutter"
        description = "Replaces standalone _ with unused1, unused2, ... in Stonecutter generated sources"
        notCompatibleWithConfigurationCache("transforms generated source files in place")
        @Suppress("OPT_IN_USAGE")
        dependsOn(sc.tasks.generate.values)
        doLast {
            val unnamedPattern = Regex("""\b_\b""")
            val genDir = sc.tasks.generatedSourcesDir.get().asFile
            genDir.walkTopDown().filter { it.isFile && it.extension == "java" }.forEach { file ->
                val original = file.readText()
                var counter = 0
                val transformed = unnamedPattern.replace(original) { "unused${++counter}" }
                if (transformed != original) file.writeText(transformed)
            }
        }
    }
    tasks.withType<JavaCompile>().configureEach { dependsOn(transformForBuild) }
}

sourceSets {
    named("test") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
}

loom {
    runs {
        register("gameTest") {
            server()
            name("Game Test")
            source(sourceSets.test.get())
            property("fabric-api.gametest")
            property("fabric-api.gametest.report-file", "${project.layout.buildDirectory.get()}/junit.xml")
        }
    }

    createRemapConfigurations(sourceSets.test.get())
}

// The only tests are Fabric server game tests (run via runGameTest); there are no JUnit tests,
// so disable the empty JUnit task to keep `build` clean.
tasks.named<Test>("test") { enabled = false }

// Only the live variant of each version-variant class belongs in this version's generated tree.
apply(from = "../../stonecutter-variants.gradle.kts")
@Suppress("UNCHECKED_CAST", "OPT_IN_USAGE")
run {
    val selectVariants = extra["selectVariants"] as (File, String, Boolean) -> Unit
    val mc = sc.current.version
    sc.tasks.generate.values.forEach { generate ->
        generate.configure { doLast { selectVariants(destinationDir, mc, true) } }
    }
}

// The active version compiles src/ itself, which also holds the other variants (Foo.java.v21_9).
tasks.withType<Jar>().matching { it.name == "sourcesJar" }.configureEach { exclude("**/*.java.v*") }
