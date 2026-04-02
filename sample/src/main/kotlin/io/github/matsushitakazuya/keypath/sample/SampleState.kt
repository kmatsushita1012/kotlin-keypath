package io.github.matsushitakazuya.keypath.sample

import io.github.matsushitakazuya.keypath.KeyPathable

@KeyPathable
data class SampleState(
    val festivals: List<String> = emptyList(),
    val selectedFestival: String? = null,
    val districts: List<String> = emptyList(),
    val sameTypeA: List<Int> = emptyList(),
    val sameTypeB: List<Int> = emptyList()
) {
    companion object
}

class Container {
    @KeyPathable
    data class NestedState(
        val value: Int = 0,
        val memo: String? = null
    ) {
        companion object
    }
}

class WrapperA {
    @KeyPathable
    data class State(
        val value: Int = 0
    ) {
        companion object
    }
}

class WrapperB {
    @KeyPathable
    data class State(
        val value: Int = 0
    ) {
        companion object
    }
}
