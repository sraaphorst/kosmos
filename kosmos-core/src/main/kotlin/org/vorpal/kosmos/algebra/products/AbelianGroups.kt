package org.vorpal.kosmos.algebra.products

import org.vorpal.kosmos.algebra.structures.AbelianGroup
import org.vorpal.kosmos.core.ops.products.BinOps
import org.vorpal.kosmos.core.ops.products.Endos

object AbelianGroups {
    fun <L : Any, R : Any> product(
        left: AbelianGroup<L>,
        right: AbelianGroup<R>
    ): AbelianGroup<Pair<L, R>> = object : AbelianGroup<Pair<L, R>> {
        override val identity = Pair(left.identity, right.identity)
        override val op = BinOps.product(left.op, right.op)
        override val inverse = Endos.product(left.inverse, right.inverse)
    }

    fun <A : Any> double(
        obj: AbelianGroup<A>
    ): AbelianGroup<Pair<A, A>> = product(obj, obj)
}
