package dev.zq.ide.split

data class NavigationTarget(
    val label: String,
    val kind: TargetKind
)

enum class TargetKind {
    DECLARATION,
    IMPLEMENTATION
}

object ImplementationTargetSelector {
    fun chooseTargets(
        declaration: NavigationTarget?,
        implementations: List<NavigationTarget>
    ): List<NavigationTarget> {
        return when {
            implementations.isNotEmpty() -> implementations
            declaration != null -> listOf(declaration)
            else -> emptyList()
        }
    }
}
