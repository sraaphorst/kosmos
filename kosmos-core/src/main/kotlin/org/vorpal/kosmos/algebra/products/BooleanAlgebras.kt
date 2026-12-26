package org.vorpal.kosmos.algebra.products

import org.vorpal.kosmos.algebra.structures.BooleanAlgebra
import org.vorpal.kosmos.core.ops.BinOp
import org.vorpal.kosmos.core.ops.Endo
import org.vorpal.kosmos.core.ops.products.BinOps
import org.vorpal.kosmos.core.ops.products.Endos

object BooleanAlgebras {
    fun <L : Any, R : Any> product(
        left: BooleanAlgebra<L>,
        right: BooleanAlgebra<R>
    ): BooleanAlgebra<Pair<L, R>> = object : BooleanAlgebra<Pair<L, R>> {
        override val join: BinOp<Pair<L, R>> = BinOps.product(left.join, right.join)
        override val meet: BinOp<Pair<L, R>> = BinOps.product(left.meet, right.meet)
        override val bottom: Pair<L, R> = Pair(left.bottom, right.bottom)
        override val top: Pair<L, R> = Pair(left.top, right.top)
        override val not: Endo<Pair<L, R>> = Endos.product(left.not, right.not)
    }

    fun <A : Any> double(
        obj: BooleanAlgebra<A>
    ): BooleanAlgebra<Pair<A, A>> = product(obj, obj)
}
