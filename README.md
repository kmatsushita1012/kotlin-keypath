# kotlin-keypath

KSPで `@KeyPathable` な data class から、`id/get/set/modify` を持つ `KeyPath` を生成するライブラリです。

## Modules

- `keypath-runtime`: `KeyPath`, `GeneratedKeyPath`, `@KeyPathable`
- `keypath-ksp`: KSP processor

## Install via JitPack

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    implementation("com.github.kmatsushita1012.kotlin-keypath:keypath-runtime:v0.1.2")
    ksp("com.github.kmatsushita1012.kotlin-keypath:keypath-ksp:v0.1.2")
}
```

## Usage

```kotlin
import io.github.matsushitakazuya.keypath.KeyPath
import io.github.matsushitakazuya.keypath.KeyPathable

@KeyPathable
data class State(
    val festivals: List<String> = emptyList(),
    val districts: List<String> = emptyList()
) {
    companion object
}

val path: KeyPath<State, List<String>> = State.districts
val next = State.districts.set(State(), listOf("A"))
```

`State.property` 形式で使うため、`companion object` は無名で宣言してください（`companion object Name` はサポートしません）。
