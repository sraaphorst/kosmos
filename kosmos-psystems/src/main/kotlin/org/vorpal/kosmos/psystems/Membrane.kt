package org.vorpal.kosmos.psystems

sealed interface Membrane {
    val id: Int
    val children: List<InnerMembrane>

    class Skin(override val children: List<InnerMembrane>): Membrane {
        override val id: Int = 0
    }
    class InnerMembrane(override val id: Int, val parent: Membrane, override val children: List<InnerMembrane>): Membrane
}
