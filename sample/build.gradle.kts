plugins {
    kotlin("jvm")
    id("com.google.devtools.ksp")
}

dependencies {
    implementation(project(":keypath-runtime"))
    ksp(project(":keypath-ksp"))

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
