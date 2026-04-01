package io.github.matsushitakazuya.keypath

data class GeneratedKeyPath<S, T>(
    override val id: String,
    private val getter: (S) -> T,
    private val setter: (S, T) -> S
) : KeyPath<S, T> {
    override fun get(source: S): T = getter(source)

    override fun set(source: S, value: T): S = setter(source, value)
}
