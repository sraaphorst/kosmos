package org.vorpal.kosmos.core.ops.products

import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.LeftAction

/** Componentwise products of [LeftAction]s that share their scalars. */
object LeftActions {
    fun <R : Any, M : Any, N : Any> product(
        left: LeftAction<R, M>,
        right: LeftAction<R, N>
    ): LeftAction<R, Pair<M, N>> =
        LeftAction("${left.symbol}${Symbols.TIMES}${right.symbol}") { r, (m, n) ->
            Pair(left(r, m), right(r, n))
        }

    fun <R : Any, M : Any> double(
        action: LeftAction<R, M>
    ): LeftAction<R, Pair<M, M>> = product(action, action)
}
