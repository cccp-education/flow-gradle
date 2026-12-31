import build.workspace.WorkspaceCatalogCoordinates

plugins {
    id("education.cccp.build.gradle-plugin")
    id("education.cccp.build.publishing")
    id("education.cccp.build.functional-test")
    id("education.cccp.build.cucumber")
    id("education.cccp.build.quality")
    // CNV-HYG-3 — engineering hygiene convention resolved from the conventions
    // source tree (see `settings.gradle.kts` source substitution).
    id("education.cccp.build.hygiene")
}

// CNV-HYG-3 — the plugin can be built autonomously (root = flow-plugin) or from
// the repository root (root = flow-gradle, `include(":flow-plugin")`). Both the
// `.github/` tree and `CHANGELOG.md` live at the repository root.
val repositoryRoot: File =
    if (rootProject.projectDir.name == "flow-plugin") {
        rootProject.projectDir.parentFile
    } else {
        rootProject.projectDir
    }
hygieneConventions {
    actionsPinned {
        enabled = true
        rootDir = repositoryRoot
    }
    changelog {
        enabled = true
        file = repositoryRoot.resolve("CHANGELOG.md").absolutePath
    }
    evals {
        enabled = true
    }
}

group = "education.cccp"
version = "0.0.1"

// GBL-014 — channel-projected BOM platform (Central = real platform, JitPack = POM-only).
// PINS-BOM-5 — channel-aware workspace-bom platform derived from the `ws` catalogue.
val workspaceBomPlatform: String =
    WorkspaceCatalogCoordinates.workspaceBomNotation(
        providers.gradleProperty("channel").getOrElse("central"),
        ws.versions.workspace.bom.get(),
    )

dependencies {
    implementation(platform(workspaceBomPlatform))

    implementation(kotlin("stdlib-jdk8"))

    // N4 — orchestration merge/close/CI (compileOnly, evite coupling)
    // TODO FLW-2 : compileOnly("education.cccp:ticket-plugin:0.0.1")
    // TODO FLW-2 : compileOnly("education.cccp:review-plugin:0.0.1")
    // (ticket-gradle et review-gradle non encore publiés — bootstrap N4)

    // Tests unitaires
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.slf4j:slf4j-api:2.0.13")
    testRuntimeOnly("ch.qos.logback:logback-classic:1.5.6")
    testImplementation("org.assertj:assertj-core:3.26.3")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.4.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.12.0")

    // Cucumber BDD (dependencies and platform BOM supplied by education.cccp.build.cucumber)
    testImplementation("io.cucumber:cucumber-junit-platform-engine")
}

gradlePlugin {
    website.set("https://github.com/cccp-education/flow-gradle/")
    vcsUrl.set("https://github.com/cccp-education/flow-gradle.git")

    plugins {
        create("flow") {
            id = "education.cccp.flow"
            implementationClass = "flow.FlowPlugin"
            displayName = "Flow Plugin"
            description = "Gradle plugin for merge/close/CI orchestration (N4)."
            tags.set(listOf("merge", "ci", "orchestration", "ticket", "review"))
        }
    }
}

publishingConventions {
    publicationType = "PLUGIN"
}

publishing {
    repositories {
        mavenCentral()
    }
}