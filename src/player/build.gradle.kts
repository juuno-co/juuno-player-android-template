import com.android.build.api.artifact.SingleArtifact
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val brand = Properties().apply {
    file("src/main/brand-config.properties").reader().use { load(it) }
}

fun brandValue(name: String): String = requireNotNull(
    brand.getProperty("brand.$name")?.takeIf { it.isNotBlank() }
) { "Missing brand.$name in $projectDir/src/main/brand-config.properties" }

// Android parses quotes, apostrophes and escapes even in generated string resources.
fun androidString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val applicationPackage = brandValue("applicationId")
val artifactName = brandValue("artifactName")
val appVersionCode = providers.gradleProperty("appVersionCode").get().toInt()
val appVersionName = providers.gradleProperty("appVersionName").get()
val playerDir = rootProject.file("player")
val keystore = file("keystore.properties")

require(applicationPackage.matches(Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+"))) {
    "Invalid brand.applicationId: $applicationPackage"
}
require(artifactName.matches(Regex("[a-zA-Z0-9_-]+"))) { "Invalid brand.artifactName: $artifactName" }

// Preserve installed launcher components and the class used by auto-start.
abstract class GenerateLauncher : DefaultTask() {
    @get:Input abstract val appId: Property<String>
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        outputDir.file("MainActivity.java").get().asFile.writeText(
            """
            package ${appId.get()}.app;
            public final class MainActivity extends co.juuno.player.android.MainActivity {}
            """.trimIndent()
        )
    }
}

val launcher = tasks.register<GenerateLauncher>("generateLauncher") {
    appId.set(applicationPackage)
    outputDir.set(layout.buildDirectory.dir("generated/launcher"))
}

android {
    namespace = applicationPackage
    compileSdk = libs.versions.compileSdk.get().toInt()

    sourceSets.getByName("main") {
        manifest.srcFile(playerDir.resolve("src/main/AndroidManifest.xml"))
        res.srcDir(playerDir.resolve("src/main/res"))
    }

    defaultConfig {
        applicationId = applicationPackage
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resValue("string", "APP_NAME", androidString(brandValue("name")))
        resValue("string", "PLAYER_URL", androidString(brandValue("playerUrl")))
        resValue("string", "CLASS_MAIN_ACTIVITY", "$applicationPackage.app.MainActivity")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    if (keystore.exists()) {
        val signing = Properties().apply { keystore.inputStream().use { load(it) } }
        signingConfigs.create("release") {
            storeFile = file(signing["storeFile"] as String)
            storePassword = signing["storePassword"] as String
            keyAlias = signing["keyAlias"] as String
            keyPassword = signing["keyPassword"] as String
        }
    }

    buildTypes.getByName("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            playerDir.resolve("proguard-rules.pro")
        )
        if (keystore.exists()) {
            signingConfig = signingConfigs.getByName("release")
        }
        ndk {
            debugSymbolLevel = "FULL"
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    // AGP 8 has no public APK filename hook.
    applicationVariants.all {
        val variant = this
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            output.outputFileName = "$artifactName-${variant.buildType.name}-v${variant.versionCode}_${variant.versionName}.apk"
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.sources.java!!.addGeneratedSourceDirectory(launcher, GenerateLauncher::outputDir)

        // Keep renamed bundles outside AGP's outputs/bundle directory to avoid task overlap.
        val suffix = variant.name.replaceFirstChar { it.uppercase() }
        val bundleName = "$artifactName-${variant.name}-v${appVersionCode}_$appVersionName.aab"
        val renameBundle = tasks.register<Copy>("rename${suffix}Bundle") {
            from(variant.artifacts.get(SingleArtifact.BUNDLE))
            into(layout.buildDirectory.dir("outputs/aab/${variant.name}"))
            rename { bundleName }
        }
        tasks.matching { it.name == "bundle$suffix" }.configureEach {
            finalizedBy(renameBundle)
        }
    }
}

dependencies {
    implementation(libs.player)
}
