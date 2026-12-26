package org.vorpal.kosmos.core.ops.products

import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.RightAction

/** Componentwise products of [RightAction]s that share their scalars. */
object RightActions {
    fun <M : Any, N : Any, S : Any> product(
        left: RightAction<M, S>,
        right: RightAction<N, S>
    ): RightAction<Pair<M, N>, S> =
        RightAction("${left.symbol}${Symbols.TIMES}${right.symbol}") { (m, n), s ->
            Pair(left(m, s), right(n, s))
        }

    fun <M : Any, S : Any> double(
        action: RightAction<M, S>
    ): RightAction<Pair<M, M>, S> = product(action, action)
}
