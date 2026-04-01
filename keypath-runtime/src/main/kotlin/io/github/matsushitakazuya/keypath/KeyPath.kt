package io.github.matsushitakazuya.keypath

interface KeyPath<S, T> {
    val id: String

    fun get(source: S): T

    fun set(source: S, value: T): S

    fun modify(source: S, transform: (T) -> T): S = set(source, transform(get(source)))
}
