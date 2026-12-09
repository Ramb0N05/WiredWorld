import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification

plugins {
    `java-library`
    `maven-publish`
    id("net.neoforged.moddev") version "2.0.149"
    jacoco
    idea
}

if (project == rootProject) {
    tasks.named<Wrapper>("wrapper") {
        distributionType = Wrapper.DistributionType.BIN
    }
}

val mod_id: String = property("mod_id") as String
val modGroup: String = property("mod_group_id") as String
// Artifact and mod version schema: {mod_version}+{mc_version}, e.g. 1.0.0+26.3
version = "${property("mod_version")}+${sc.current.version}"
group = modGroup

val mcVersion: String = property("minecraft_version") as String
val mcVersionRange: String = property("minecraft_version_range") as String
val neoVersion: String = property("neo_version") as String
val loaderVersionRange: String = property("loader_version_range") as String
val modName: String = property("mod_name") as String
val modLicense: String = property("mod_license") as String
val modVersion: String = property("mod_version") as String
val javaVersion: Int = (property("java_version") as String).toInt()

val isLegacyMc = sc.current.parsed < "26.1"

sourceSets.main {
    resources {
        srcDir("src/generated/resources")
        exclude("**/*.bbmodel")
        exclude("src/generated/**/.cache")
    }
}

repositories {
    mavenCentral()
}

base {
    archivesName = mod_id
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion)
    }
}

// Unit tests read repository files via relative paths; run them from the shared root.
tasks.withType<Test>().configureEach {
    workingDir = rootProject.projectDir
}

// Client-only sources live in their own source set so the wiredworld-client
// artifact never contains docker-java classes (REQ-VAR-04).
sourceSets {
    create("client") {
        java.srcDir("src/client/java")
        resources.srcDir("src/client/resources")
        compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output + sourceSets.main.get().runtimeClasspath
    }
    create("gametest") {
        java.srcDir("src/gametest/java")
        compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output + sourceSets.main.get().runtimeClasspath
    }
    create("integrationTest") {
        java.srcDir("src/integrationTest/java")
        compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output + sourceSets.main.get().runtimeClasspath
    }
}

neoForge {
    version = neoVersion

    if (isLegacyMc) {
        parchment {
            mappingsVersion = property("parchment_mappings_version") as String
            minecraftVersion = property("parchment_minecraft_version") as String
        }
    }

    runs {
        register("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", mod_id)
        }
        register("server") {
            server()
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", mod_id)
        }
        register("gameTestServer") {
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", mod_id)
            systemProperty("wiredworld.mockDocker", "true")
        }
        register("data") {
            if (isLegacyMc) {
                data()
            } else {
                clientData()
            }
            programArguments.addAll("--mod", mod_id, "--all", "--output",
                rootProject.file("src/generated/resources/").absolutePath, "--existing",
                rootProject.file("src/main/resources/").absolutePath)
        }
        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = org.slf4j.event.Level.DEBUG
        }
    }

    mods {
        register(mod_id) {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets["client"])
            sourceSet(sourceSets["gametest"])
        }
    }
}

configurations {
    if (isLegacyMc) {
        // 1.21.1: extra runtime configuration folded into the runtime classpath
        maybeCreate("additionalRuntimeClasspath")
        named("runtimeClasspath") { extendsFrom(named("additionalRuntimeClasspath").get()) }
    }
    named("gametestRuntimeClasspath") { extendsFrom(named("gametestImplementation").get()) }
    named("integrationTestRuntimeClasspath") { extendsFrom(named("integrationTestImplementation").get()) }
}

// Embedded via Jar-in-Jar under EPL-2.0 (REQ-GRAPH-01) and Apache-2.0 (REQ-DOC-01)
val jgrapht = "org.jgrapht:jgrapht-core:${property("jgrapht_version")}"
val apfloat = "org.apfloat:apfloat:${property("apfloat_version")}"
val jheaps = "org.jheaps:jheaps:${property("jheaps_version")}"
val dockerApi = "com.github.docker-java:docker-java-api:${property("docker_java_version")}"
val dockerCore = "com.github.docker-java:docker-java-core:${property("docker_java_version")}"
val dockerTransport = "com.github.docker-java:docker-java-transport:${property("docker_java_version")}"
val dockerOkhttp = "com.github.docker-java:docker-java-transport-okhttp:${property("docker_java_version")}"
val okhttp = "com.squareup.okhttp3:okhttp:${property("okhttp_version")}"
val okio = "com.squareup.okio:okio:${property("okio_version")}"
val jacksonDatabind = "com.fasterxml.jackson.core:jackson-databind:${property("jackson_version")}"
val jacksonCore = "com.fasterxml.jackson.core:jackson-core:${property("jackson_version")}"
val jacksonAnnotations = "com.fasterxml.jackson.core:jackson-annotations:${property("jackson_version")}"
val commonsIo = "commons-io:commons-io:${property("commons_io_version")}"
val commonsCompress = "org.apache.commons:commons-compress:${property("commons_compress_version")}"
val commonsLang3 = "org.apache.commons:commons-lang3:${property("commons_lang3_version")}"
val guava = "com.google.guava:guava:${property("guava_version")}"
val jna = "net.java.dev.jna:jna:${property("jna_version")}"
val bcPkix = "org.bouncycastle:bcpkix-jdk18on:${property("bouncycastle_version")}"
val bcProv = "org.bouncycastle:bcprov-jdk18on:${property("bouncycastle_version")}"
val bcUtil = "org.bouncycastle:bcutil-jdk18on:${property("bouncycastle_version")}"

val embeddedDeps = listOf(
    jgrapht, apfloat, jheaps, dockerApi, dockerCore, dockerTransport, dockerOkhttp,
    okhttp, okio, jacksonDatabind, jacksonCore, jacksonAnnotations, commonsIo,
    commonsCompress, commonsLang3, guava, jna, bcPkix, bcProv, bcUtil,
)

dependencies {
    jarJar("org.jgrapht:jgrapht-core:${property("jgrapht_version")}")
    jarJar("org.apfloat:apfloat:${property("apfloat_version")}")
    jarJar("org.jheaps:jheaps:${property("jheaps_version")}")
    jarJar("com.github.docker-java:docker-java-api:${property("docker_java_version")}")
    jarJar("com.github.docker-java:docker-java-core:${property("docker_java_version")}")
    jarJar("com.github.docker-java:docker-java-transport:${property("docker_java_version")}")
    jarJar("com.github.docker-java:docker-java-transport-okhttp:${property("docker_java_version")}")
    jarJar("com.squareup.okhttp3:okhttp:${property("okhttp_version")}")
    jarJar("com.squareup.okio:okio:${property("okio_version")}")
    jarJar("com.fasterxml.jackson.core:jackson-databind:${property("jackson_version")}")
    jarJar("com.fasterxml.jackson.core:jackson-core:${property("jackson_version")}")
    jarJar("com.fasterxml.jackson.core:jackson-annotations:${property("jackson_version")}")
    // commons-io, commons-compress, commons-lang3, guava and jna are NOT
    // jarjar-embedded: both supported Minecraft versions (1.21.1 and 26.3)
    // already ship these libraries as platform modules. Embedding them again
    // makes ModLauncher module resolution fail on 1.21.1 with
    // "Module org.jheaps reads more than one module named
    // org.apache.commons.compress" (ResolutionException). They remain on the
    // compile classpath through the Minecraft dependency set (embeddedDeps).
    jarJar("org.bouncycastle:bcpkix-jdk18on:${property("bouncycastle_version")}")
    jarJar("org.bouncycastle:bcprov-jdk18on:${property("bouncycastle_version")}")
    jarJar("org.bouncycastle:bcutil-jdk18on:${property("bouncycastle_version")}")

    embeddedDeps.forEach {
        implementation(it)
        if (isLegacyMc) {
            add("additionalRuntimeClasspath", it)
        } else {
            runtimeOnly(it)
        }
    }

    testImplementation("org.junit.jupiter:junit-jupiter:${property("junit_version")}")
    testImplementation("it.unimi.dsi:fastutil:8.5.15")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    "integrationTestImplementation"("org.junit.jupiter:junit-jupiter:${property("junit_version")}")
    "integrationTestImplementation"("org.testcontainers:testcontainers:${property("testcontainers_version")}")
    "integrationTestImplementation"("org.testcontainers:junit-jupiter:${property("testcontainers_version")}")
    "integrationTestRuntimeOnly"("org.junit.platform:junit-platform-launcher")
}

tasks.register<Test>("integrationTest") {
    description = "Runs Docker integration tests (I suite); skipped automatically without Docker (REQ-TST-03)."
    group = "verification"
    testClassesDirs = sourceSets["integrationTest"].output.classesDirs
    classpath = sourceSets["integrationTest"].runtimeClasspath
    useJUnitPlatform()
    shouldRunAfter(tasks.named("test"))
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    finalizedBy(tasks.named("jacocoTestReport"))
}

tasks.named<JacocoReport>("jacocoTestReport") {
    dependsOn(tasks.named("test"))
    reports {
        xml.required = true
        html.required = true
    }
}

// Second build artifact: wiredworld-client (minimal client, no docker code) (REQ-VAR-01).
val clientModMetadata = tasks.register<ProcessResources>("generateClientModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "neo_version" to neoVersion,
        "loader_version_range" to loaderVersionRange,
        "mod_id" to mod_id,
        "mod_name" to modName,
        "mod_license" to modLicense,
        "mod_version" to version.toString(),
    )
    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from(rootProject.file("src/client/templates"))
    into("build/generated/sources/clientModMetadata")
}

tasks.register<Jar>("clientJar") {
    archiveClassifier = "client"
    archiveBaseName = "wiredworld-client"
    from(sourceSets["client"].output)
    // Client code references shared main classes (ModNetworking, ModSounds,
    // DeviceBlock, config, ...). Ship all main classes except the docker engine
    // adapter package so the client jar stays docker-free (REQ-VAR-04/07) but
    // fully functional on its own.
    from(sourceSets["main"].output) {
        exclude("com/wiredworld/docker/**")
        // WiredWorld and NetworkSimulationManager reference the docker adapter
        // in field types, so they cannot be loaded from the docker-free client jar.
        exclude("com/wiredworld/WiredWorld*.class")
        exclude("com/wiredworld/network/NetworkSimulationManager*.class")
        exclude("META-INF/**")
    }
    from(clientModMetadata)
}

// The full artifact also ships the client GUI classes so right-click GUIs work
// with a single jar on client and server (the separate client artifact stays
// minimal and docker-free, REQ-VAR-01/REQ-VAR-04).
tasks.named<Jar>("jar") {
    from(sourceSets["client"].output)
}

tasks.named("build") {
    dependsOn(tasks.named("clientJar"))
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version" to mcVersion,
        "minecraft_version_range" to mcVersionRange,
        "neo_version" to neoVersion,
        "loader_version_range" to loaderVersionRange,
        "mod_id" to mod_id,
        "mod_name" to modName,
        "mod_license" to modLicense,
        "mod_version" to version.toString(),
    )
    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from(rootProject.file("src/main/templates"))
    into("build/generated/sources/modMetadata")
}
sourceSets.main {
    resources.srcDir(generateModMetadata)
}
neoForge.ideSyncTask(generateModMetadata)

// Collects the jars of this version into build/libs/{mod_version}/ for the release workflow.
tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds mod jars and copies results to build/libs/{mod version}/"
    from(tasks.named<Jar>("jar").flatMap { it.archiveFile },
        tasks.named<Jar>("clientJar").flatMap { it.archiveFile })
    into(layout.buildDirectory.dir("libs/$modVersion"))
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            url = uri("file://${project.projectDir}/repo")
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn(tasks.named("test"))
    executionData(fileTree(layout.buildDirectory.dir("jacoco")) { include("*.exec") })
    sourceDirectories.from(files(sourceSets["main"].java.srcDirs))
    classDirectories.from(files(sourceSets["main"].output.classesDirs))
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
            includes = listOf("com.wiredworld.core.*", "com.wiredworld.network.*", "com.wiredworld.docker.*")
        }
    }
}
