package org.vorpal.kosmos.core.ops.products

import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.BinOp

/** Componentwise products of [BinOp]s. */
object BinOps {
    fun <L : Any, R : Any> product(
        left: BinOp<L>,
        right: BinOp<R>
    ): BinOp<Pair<L, R>> =
        BinOp("${left.symbol}${Symbols.TIMES}${right.symbol}") { x, y ->
            Pair(
                left(x.first, y.first),
                right(x.second, y.second)
            )
        }

    fun <A : Any> double(
        op: BinOp<A>
    ): BinOp<Pair<A, A>> = product(op, op)
}
