// UniversalAdmin Placeholders - an official extension: PlaceholderAPI
// placeholders (%universaladmin_...%) for scoreboards, tab lists and chat
// formats. A separate plugin jar, built only against UniversalAdmin's public
// API like any third-party extension.

plugins {
    java
}

group = "dev.universaladmin.placeholders"
version = "2.0.0"
base.archivesName.set("universaladmin-placeholderapi")

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    // Java 21 bytecode like every UniversalAdmin jar - see gradle.properties.
    disableAutoTargetJvm()
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") { name = "papermc" }
    // UniversalAdmin's releases - its jar contains the extension API.
    maven("https://api.modrinth.com/maven") { name = "modrinth" }
    maven("https://repo.extendedclip.com/releases/") { name = "placeholderapi" }
}

/** UniversalAdmin to compile against: a local build (-PuniversaladminJar=...) or the release from Modrinth. */
val universalAdmin: Any = providers.gradleProperty("universaladminJar").orNull?.let { files(it) }
    ?: "maven.modrinth:universaladmin:${property("universaladminVersion")}"

dependencies {
    compileOnly(universalAdmin)
    compileOnly("io.papermc.paper:paper-api:${property("paperApiVersion")}")
    compileOnly("me.clip:placeholderapi:${property("placeholderApiVersion")}")

    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(universalAdmin)
    testImplementation("io.papermc.paper:paper-api:${property("paperApiVersion")}")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.add("-parameters")
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    val props = mapOf("version" to project.version)
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}

// Every jar carries its license (GPL-3.0-or-later).
tasks.withType<Jar>().configureEach {
    from("LICENSE") {
        into("META-INF")
    }
}

// Compiling against one version proves nothing for the others: the jar runs on
// every Paper version from 1.21.7 on, with every UniversalAdmin and every
// PlaceholderAPI from their oldest supported versions on. This checks every API
// member it uses against the oldest and the newest of the three
// (gradle/binary-check/BinCheck.java); gradle/binary-check/newer-api.txt lists
// what the code only touches after checking the version of the running
// UniversalAdmin.
val binaryCompatibilitySets = mapOf(
    "oldest" to listOf("io.papermc.paper:paper-api:1.21.7-R0.1-SNAPSHOT",
            "maven.modrinth:universaladmin:${property("oldestUniversaladminVersion")}",
            "me.clip:placeholderapi:${property("oldestPlaceholderApiVersion")}"),
    "1.21.11" to listOf("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT", universalAdmin,
            "me.clip:placeholderapi:${property("placeholderApiVersion")}"),
    "newest" to listOf("io.papermc.paper:paper-api:${property("paperApiVersion")}", universalAdmin,
            "me.clip:placeholderapi:${property("placeholderApiVersion")}"),
)
val binaryCompatibility = tasks.register("binaryCompatibility") {
    group = "verification"
    description = "Checks every API member the plugin jar uses against the oldest and newest supported Paper, UniversalAdmin and PlaceholderAPI."
    val pluginJar = tasks.jar.flatMap { it.archiveFile }
    inputs.file(pluginJar)
    val java25 = javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(25)) }
    val checker = layout.projectDirectory.file("gradle/binary-check/BinCheck.java").asFile
    val newerApi = layout.projectDirectory.file("gradle/binary-check/newer-api.txt").asFile
    val output = layout.buildDirectory.dir("binary-check")
    doLast {
        binaryCompatibilitySets.forEach { (name, libraries) ->
            val api = configurations.detachedConfiguration(*libraries.map { dependencies.create(it) }.toTypedArray()).resolve()
            val list = output.get().file("$name.txt").asFile
            list.parentFile.mkdirs()
            list.writeText(api.joinToString("\n") { it.absolutePath })
            val arguments = mutableListOf(java25.get().executablePath.asFile.absolutePath, checker.absolutePath,
                    pluginJar.get().asFile.absolutePath, list.absolutePath)
            if (name == "oldest") {
                arguments.add(newerApi.absolutePath)
            }
            val result = providers.exec {
                commandLine(arguments)
                isIgnoreExitValue = true
            }
            logger.lifecycle(result.standardOutput.asText.get().trim())
            if (result.result.get().exitValue != 0) {
                throw GradleException("The plugin jar uses API that is missing in the $name set $libraries - see above."
                        + result.standardError.asText.get())
            }
        }
    }
}

tasks.check {
    dependsOn(binaryCompatibility)
}

tasks.register("printVersion") {
    group = "help"
    description = "Prints the project version (used by the release workflow's tag check)."
    val projectVersion = project.version.toString()
    doLast { println(projectVersion) }
}

// The release asset that lets UniversalAdmin install this version over an older
// major version on its own - only when gradle.properties has a line for this
// major version, so a release with breaking changes is protected by default.
// Part of `assemble`, so a mistake in that line fails every build and not first
// the release.
val autoUpdateMarker = tasks.register("autoUpdateMarker") {
    group = "distribution"
    description = "Writes auto-update-from-<version>.txt if this major version may replace an older one automatically."
    val releaseVersion = project.version.toString()
    val key = "autoUpdateFrom." + releaseVersion.substringBefore('.')
    val oldest = providers.gradleProperty(key).map { it.trim() }.orElse("")
    val folder = layout.buildDirectory.dir("auto-update")
    inputs.property("version", releaseVersion)
    inputs.property("oldest", oldest)
    outputs.dir(folder)
    doLast {
        val target = folder.get().asFile
        target.deleteRecursively()
        target.mkdirs()
        val from = oldest.get()
        if (from.isNotEmpty()) {
            require(Regex("""\d+\.\d+\.\d+""").matches(from)) { "$key in gradle.properties is not a version like 1.0.0: '$from'" }
            target.resolve("auto-update-from-$from.txt").writeText(
                "UniversalAdmin Placeholders $releaseVersion has no breaking changes compared with $from and newer versions: "
                        + "servers running one of them may install it on their own.\n")
        }
    }
}

tasks.assemble {
    dependsOn(autoUpdateMarker)
}
