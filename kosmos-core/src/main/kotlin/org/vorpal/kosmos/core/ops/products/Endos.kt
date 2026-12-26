package org.vorpal.kosmos.core.ops.products

import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.Endo

/** Componentwise products of [Endo]s. */
object Endos {
    fun <L, R> product(
        left: Endo<L>,
        right: Endo<R>
    ): Endo<Pair<L, R>> =
        Endo("${left.symbol}${Symbols.TIMES}${right.symbol}") { (x, y) ->
            Pair(left(x), right(y))
        }

    fun <A> double(
        op: Endo<A>
    ): Endo<Pair<A, A>> = product(op, op)
}
