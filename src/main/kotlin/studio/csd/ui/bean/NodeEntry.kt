package studio.csd.ui.bean

import studio.csd.model.CsdDocument.SceneNode

public data class NodeEntry(
    val id: Int,
    val depth: Int,
    val node: SceneNode,
    val left: Double,
    val bottom: Double
)
