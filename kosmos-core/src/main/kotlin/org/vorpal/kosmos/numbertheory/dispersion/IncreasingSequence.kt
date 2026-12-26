package org.vorpal.kosmos.numbertheory.dispersion

import org.vorpal.kosmos.functional.datastructures.Option
import org.vorpal.kosmos.functional.datastructures.forAll
import org.vorpal.kosmos.functional.datastructures.getOrNull
import java.math.BigInteger

/**
 * A strictly increasing sequence of positive integers `s : ℕ⁺ → ℕ⁺`, indexed from 1.
 *
 * It is given by two operations that determine each other: [nth], and the counting function [count].
 * They satisfy, for all `n ≥ 1`:
 * ```
 * s(n) < s(n + 1)
 * count(s(n)) = n
 * ```
 */
interface IncreasingSequence {
    /**
     * The term `s(n)`, for `n ≥ 1`.
     *
     * @throws IllegalArgumentException if [n] is not positive
     */
    fun nth(n: BigInteger): BigInteger

    /** The number of terms that are at most [x], i.e. `#{ n ≥ 1 : s(n) ≤ x }`. This is 0 if [x] is not positive. */
    fun count(x: BigInteger): BigInteger

    /**
     * How many positive integers are *not* in the sequence, or [Option.None] if there are infinitely many.
     *
     * A sequence that misses only finitely many positive integers must override this: otherwise
     * [complementNth] and [complement] search forever once the complement is exhausted.
     */
    val complementSize: Option<BigInteger>
        get() = Option.None

    /** Whether [x] is a term of the sequence. */
    operator fun contains(x: BigInteger): Boolean {
        val n = count(x)
        return n.signum() > 0 && nth(n) == x
    }

    /**
     * The [r]-th positive integer that is not in the sequence, for `r ≥ 1`.
     *
     * This is the least `m` with `m − count(m) = r`. It is found by iterating `m ← r + count(m)` from
     * `m = r`, which increases to the answer without passing it.
     *
     * @throws IllegalArgumentException if [r] is not positive, or is larger than [complementSize]
     */
    fun complementNth(r: BigInteger): BigInteger {
        requirePositive(r)
        require(complementSize.forAll { r <= it }) {
            "There are only ${complementSize.getOrNull()} positive integers missing from this sequence, got: $r"
        }
        return leastFixedPoint(r) { m -> r + count(m) }
    }

    /** The terms `s(1), s(2), …` */
    fun asSequence(): Sequence<BigInteger> =
        positiveIntegers().map(::nth)

    /** The positive integers that are not in the sequence, in increasing order: finite if [complementSize] is. */
    fun complement(): Sequence<BigInteger> = sequence {
        var found = BigInteger.ZERO
        var index = BigInteger.ONE
        var term = nth(index)
        var candidate = BigInteger.ONE

        while (complementSize.forAll { found < it }) {
            if (candidate == term) {
                index += BigInteger.ONE
                term = nth(index)
            } else {
                yield(candidate)
                found += BigInteger.ONE
            }
            candidate += BigInteger.ONE
        }
    }
}

internal fun requirePositive(n: BigInteger) =
    require(n.signum() > 0) { "Expected a positive integer, got: $n" }

internal fun positiveIntegers(): Sequence<BigInteger> =
    generateSequence(BigInteger.ONE) { it + BigInteger.ONE }

/** Iterate the increasing function [f] from [start], where `start ≤ f(start)`, until it is stationary. */
internal inline fun leastFixedPoint(start: BigInteger, f: (BigInteger) -> BigInteger): BigInteger {
    var current = start
    while (true) {
        val next = f(current)
        if (next == current) return current
        current = next
    }
}
