// Bản web: dùng lại nguyên Model, Controller, View của app Android; chỉ thêm phần thay thế lớp java.* ở src/webMain.
import groovy.json.JsonOutput

plugins {
    kotlin("multiplatform")
    kotlin("plugin.compose")
    id("org.jetbrains.compose")
}

val gopNoiDung by tasks.registering {
    description = "Gộp JSON nội dung thành một file để trình duyệt chỉ tải một lần."
    val nguon = rootProject.file("app/src/main/assets/noi-dung")
    val dich = file("src/webMain/composeResources/files/noi-dung.json")
    inputs.dir(nguon)
    outputs.file(dich)
    doLast {
        val m = nguon.walk().filter { it.isFile && it.name != "bang-tra.json" }.sorted().associate { it.relativeTo(nguon).invariantSeparatorsPath to it.readText() }
        dich.writeText(JsonOutput.toJson(m))
    }
}
tasks.matching { it.name.startsWith("copyNonXmlValueResources") || it.name.startsWith("convertXmlValueResources") }.configureEach { dependsOn(gopNoiDung) }

kotlin {
    js { outputModuleName = "app"; browser(); binaries.executable() }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs { outputModuleName = "app"; browser(); binaries.executable() }
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.components.resources)
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
        }
        webMain {
            kotlin.srcDir(rootProject.file("app/src/main/java"))
            kotlin.exclude("vn/hockinhdich/view/MainActivity.kt", "vn/hockinhdich/controller/UngDung.kt")
        }
    }
}

compose.resources { packageOfResClass = "vn.hockinhdich.web" }
