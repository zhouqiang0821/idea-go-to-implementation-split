package dev.zq.ide.split

import kotlin.test.Test
import kotlin.test.assertEquals

class ImplementationTargetSelectorTest {
    @Test
    fun `uses implementations when implementations exist`() {
        val declaration = NavigationTarget("serviceMethod", TargetKind.DECLARATION)
        val implementations = listOf(
            NavigationTarget("implOne", TargetKind.IMPLEMENTATION),
            NavigationTarget("implTwo", TargetKind.IMPLEMENTATION)
        )

        val selected = ImplementationTargetSelector.chooseTargets(declaration, implementations)

        assertEquals(implementations, selected)
    }

    @Test
    fun `falls back to declaration when no implementation exists`() {
        val declaration = NavigationTarget("plainMethod", TargetKind.DECLARATION)

        val selected = ImplementationTargetSelector.chooseTargets(declaration, emptyList())

        assertEquals(listOf(declaration), selected)
    }
}
