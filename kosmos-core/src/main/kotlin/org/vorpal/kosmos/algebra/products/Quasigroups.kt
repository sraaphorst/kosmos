package org.vorpal.kosmos.algebra.products

import org.vorpal.kosmos.algebra.structures.Quasigroup
import org.vorpal.kosmos.core.ops.products.BinOps

object Quasigroups {
    fun <L : Any, R : Any> product(
        left: Quasigroup<L>,
        right: Quasigroup<R>
    ): Quasigroup<Pair<L, R>> = object : Quasigroup<Pair<L, R>> {
        override val op = BinOps.product(left.op, right.op)
        override val leftDiv = BinOps.product(left.leftDiv, right.leftDiv)
        override val rightDiv = BinOps.product(left.rightDiv, right.rightDiv)
    }

    fun <A : Any> double(
        obj: Quasigroup<A>
    ): Quasigroup<Pair<A, A>> = product(obj, obj)
}
