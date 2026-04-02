package io.github.matsushitakazuya.keypath.sample

import kotlin.test.Test
import kotlin.test.assertEquals

class SampleStateKeyPathTest {
    @Test
    fun id_is_fqcn_plus_property_name() {
        assertEquals(
            "io.github.matsushitakazuya.keypath.sample.SampleState.districts",
            SampleState.districts.id
        )
    }

    @Test
    fun set_uses_copy_equivalent_behavior() {
        val current = SampleState(festivals = listOf("A"), districts = listOf("X"))

        val updated = SampleState.districts.set(current, listOf("Y", "Z"))

        assertEquals(listOf("A"), updated.festivals)
        assertEquals(listOf("Y", "Z"), updated.districts)
    }

    @Test
    fun modify_supports_nullable_and_transform() {
        val current = SampleState(selectedFestival = null)

        val updated = SampleState.selectedFestival.modify(current) { "Festival" }

        assertEquals("Festival", updated.selectedFestival)
    }

    @Test
    fun same_type_properties_have_distinct_ids() {
        assertEquals(
            "io.github.matsushitakazuya.keypath.sample.SampleState.sameTypeA",
            SampleState.sameTypeA.id
        )
        assertEquals(
            "io.github.matsushitakazuya.keypath.sample.SampleState.sameTypeB",
            SampleState.sameTypeB.id
        )
    }

    @Test
    fun nested_class_keypath_is_generated() {
        val current = Container.NestedState(value = 1, memo = null)

        val updated = Container.NestedState.memo.set(current, "ok")

        assertEquals("io.github.matsushitakazuya.keypath.sample.Container.NestedState.memo", Container.NestedState.memo.id)
        assertEquals("ok", updated.memo)
        assertEquals(1, updated.value)
    }

    @Test
    fun same_simple_name_in_different_owners_does_not_conflict() {
        assertEquals("io.github.matsushitakazuya.keypath.sample.WrapperA.State.value", WrapperA.State.value.id)
        assertEquals("io.github.matsushitakazuya.keypath.sample.WrapperB.State.value", WrapperB.State.value.id)
    }
}
