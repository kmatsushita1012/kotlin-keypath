plugins {
    kotlin("jvm")
}

dependencies {
    implementation(project(":keypath-runtime"))
    implementation("com.google.devtools.ksp:symbol-processing-api:2.2.20-2.0.4")
    implementation("com.squareup:kotlinpoet:1.18.1")
    implementation("com.squareup:kotlinpoet-ksp:1.18.1")

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
