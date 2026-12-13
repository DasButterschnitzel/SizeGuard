import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.pdfbox)

    testFixturesImplementation(libs.pdfbox)
    testFixturesImplementation(libs.kotlinx.coroutines.core)
}

tasks.test {
    maxHeapSize = "2g"
    // Testberichte (Größen, Stufen) landen in build/reports/export; die Tests schreiben sie selbst.
    systemProperty("export.report.dir", layout.buildDirectory.dir("reports/export").get().asFile.absolutePath)
    testLogging { events("passed", "skipped", "failed"); showStandardStreams = true }
}

// Schreibt den synthetischen Testdatensatz (keine echten Dokumente) in einen Ordner,
// z. B. zum Kopieren auf ein Testgerät: ./gradlew :core:writeTestImages -Pout=/pfad
tasks.register<JavaExec>("writeTestImages") {
    group = "verification"
    description = "Erzeugt synthetische Testfotos (Dokumente, Tabellen, Farbfotos, EXIF-Drehungen, defekte Dateien)."
    classpath = sourceSets["testFixtures"].runtimeClasspath
    mainClass.set("de.passtinsportal.testdata.TestDataSetKt")
    args(providers.gradleProperty("out").orElse(layout.buildDirectory.dir("testbilder").get().asFile.absolutePath).get())
}
