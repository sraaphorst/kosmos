package org.vorpal.kosmos.core.ops.products

import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.TernOp

/** Componentwise products of [TernOp]s. */
object TernOps {
    fun <L : Any, R : Any> product(
        left: TernOp<L>,
        right: TernOp<R>
    ): TernOp<Pair<L, R>> =
        TernOp("${left.symbol}${Symbols.TIMES}${right.symbol}") { x, y, z ->
            Pair(
                left(x.first, y.first, z.first),
                right(x.second, y.second, z.second)
            )
        }

    fun <A : Any> double(
        op: TernOp<A>
    ): TernOp<Pair<A, A>> = product(op, op)
}
