package org.vorpal.kosmos.numbertheory.dispersion

import org.vorpal.kosmos.functional.datastructures.Option
import org.vorpal.kosmos.numbertheory.primes.PrimeSequence
import java.math.BigInteger

/** Instances of [IncreasingSequence]. All of them have `s(1) ≥ 2`, so each one has a [Dispersion]. */
object IncreasingSequences {
    /** The multiples of [k]: `s(n) = kn`, for `k ≥ 2`. */
    fun multiples(k: BigInteger): IncreasingSequence {
        require(k > BigInteger.ONE) { "k must be at least 2, got: $k" }
        return object : IncreasingSequence {
            override fun nth(n: BigInteger): BigInteger {
                requirePositive(n)
                return k * n
            }

            override fun count(x: BigInteger): BigInteger =
                x.max(BigInteger.ZERO) / k
        }
    }

    /** The integers greater than [k]: `s(n) = n + k`, for `k ≥ 1`. Only `1, …, k` are missing. */
    fun shift(k: BigInteger): IncreasingSequence {
        requirePositive(k)
        return object : IncreasingSequence {
            override val complementSize = Option.Some(k)

            override fun nth(n: BigInteger): BigInteger {
                requirePositive(n)
                return n + k
            }

            override fun count(x: BigInteger): BigInteger =
                (x - k).max(BigInteger.ZERO)
        }
    }

    /**
     * The upper Wythoff sequence `s(n) = ⌊nφ²⌋ = n + ⌊nφ⌋`, where `φ` is the golden ratio: 2, 5, 7, 10, 13, …
     * (OEIS A001950).
     *
     * It is a Beatty sequence, and its complement is the lower Wythoff sequence `⌊nφ⌋`. All of the
     * arithmetic is exact.
     *
     * This does not generate the Wythoff array: for that, see [WythoffShift].
     */
    object UpperWythoff : IncreasingSequence {
        override fun nth(n: BigInteger): BigInteger {
            requirePositive(n)
            return n + floorPhi(n)
        }

        /**
         * `s(n) ≤ x` exactly when `nφ² < x + 1`. With `m = x + 1` and `1/φ² = 2 − φ`, the number of such
         * `n` is `⌊2m − mφ⌋ = 2m − ⌊mφ⌋ − 1`, since `mφ` is never an integer.
         */
        override fun count(x: BigInteger): BigInteger {
            if (x.signum() <= 0) return BigInteger.ZERO
            val m = x + BigInteger.ONE
            return m * BigInteger.TWO - floorPhi(m) - BigInteger.ONE
        }
    }

    /**
     * The sequence `s(n) = ⌊(n + 1)φ⌋ − 1` that generates the Wythoff array ([Dispersions.Wythoff]):
     * 2, 3, 5, 7, 8, 10, 11, 13, …
     *
     * It shifts Fibonacci representations. Every positive integer is a sum of distinct, nonconsecutive
     * Fibonacci numbers in exactly one way (Zeckendorf's theorem), and `s` replaces each of them by the
     * next Fibonacci number: `4 = 3 + 1` becomes `5 + 2 = 7`. All of the arithmetic is exact.
     */
    object WythoffShift : IncreasingSequence {
        override fun nth(n: BigInteger): BigInteger {
            requirePositive(n)
            return floorPhi(n + BigInteger.ONE) - BigInteger.ONE
        }

        /**
         * `s(n) ≤ x` exactly when `(n + 1)φ < x + 2`. With `m = x + 2` and `1/φ = φ − 1`, the number of
         * such `n` is `⌊m(φ − 1)⌋ − 1`.
         */
        override fun count(x: BigInteger): BigInteger {
            if (x.signum() <= 0) return BigInteger.ZERO
            val m = x + BigInteger.TWO
            return floorPhi(m) - m - BigInteger.ONE
        }
    }

    /**
     * The sequence `s(n) = ⌊nφ + 1/2⌋`, the integer nearest to `nφ`, that generates the Stolarsky array
     * ([Dispersions.Stolarsky]): 2, 3, 5, 6, 8, 10, 11, 13, … All of the arithmetic is exact.
     */
    object NearestPhiMultiple : IncreasingSequence {
        override fun nth(n: BigInteger): BigInteger {
            requirePositive(n)
            return (n + BigInteger.ONE + sqrtFiveTimes(n)) / BigInteger.TWO
        }

        /**
         * `s(n) ≤ x` exactly when `nφ < x + 1/2`. With `k = 2x + 1` and `1/φ = (√5 − 1)/2`, the number of
         * such `n` is `⌊(k√5 − k)/4⌋`.
         */
        override fun count(x: BigInteger): BigInteger {
            if (x.signum() <= 0) return BigInteger.ZERO
            val k = x * BigInteger.TWO + BigInteger.ONE
            return (sqrtFiveTimes(k) - k) / FOUR
        }
    }

    /**
     * The primes, where [count] is the prime-counting function `π(x)` (OEIS A000040, A000720).
     *
     * This is backed by [PrimeSequence], which finds every prime up to the point needed by trial division,
     * so it is only practical for small values.
     */
    object Primes : IncreasingSequence {
        /**
         * The primes `PrimeSequence(0), …, PrimeSequence(frontier)` have been computed. They are always
         * computed in increasing order, since each one recurses on the one before it.
         */
        @Volatile
        private var frontier = 0

        override fun nth(n: BigInteger): BigInteger {
            requirePositive(n)
            val index = n.intValueExact() - 1
            advanceWhile { it < index }
            return PrimeSequence(index)
        }

        override fun count(x: BigInteger): BigInteger {
            var high = advanceWhile { PrimeSequence(it) <= x }

            // Find the least index whose prime exceeds x: high always has that property.
            var low = 0
            while (low < high) {
                val mid = (low + high) ushr 1
                if (PrimeSequence(mid) <= x) low = mid + 1 else high = mid
            }
            return low.toBigInteger()
        }

        private inline fun advanceWhile(condition: (Int) -> Boolean): Int {
            var i = frontier
            while (condition(i)) {
                i += 1
                PrimeSequence(i)
                frontier = i
            }
            return i
        }
    }

    /**
     * The composite numbers: 4, 6, 8, 9, 10, … (OEIS A002808). The complement is 1 together with the primes.
     *
     * This has the same practical limits as [Primes].
     */
    object Composites : IncreasingSequence {
        /** The least `m` with `count(m) = n`, i.e. with `m = n + 1 + π(m)`. */
        override fun nth(n: BigInteger): BigInteger {
            requirePositive(n)
            val start = n + BigInteger.ONE
            return leastFixedPoint(start) { m -> start + Primes.count(m) }
        }

        override fun count(x: BigInteger): BigInteger =
            if (x.signum() <= 0) BigInteger.ZERO
            else x - BigInteger.ONE - Primes.count(x)
    }

    private val FOUR = BigInteger.valueOf(4L)
    private val FIVE = BigInteger.valueOf(5L)

    /** `⌊n√5⌋`, for `n ≥ 0`. */
    private fun sqrtFiveTimes(n: BigInteger): BigInteger =
        (FIVE * n * n).sqrt()

    /** `⌊nφ⌋ = ⌊(n + n√5) / 2⌋`, for `n ≥ 0`. */
    private fun floorPhi(n: BigInteger): BigInteger =
        (n + sqrtFiveTimes(n)) / BigInteger.TWO
}
