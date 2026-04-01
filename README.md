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
    implementation("com.github.matsushitakazuya.kotlin-keypath:keypath-runtime:0.1.0")
    ksp("com.github.matsushitakazuya.kotlin-keypath:keypath-ksp:0.1.0")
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
