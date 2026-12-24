pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    // Bản web cần tự thêm kho tải Node và Binaryen nên không chặn kho của từng module.
    repositories { google(); mavenCentral() }
}
rootProject.name = "hoc-kinh-dich"
include(":app", ":web")
