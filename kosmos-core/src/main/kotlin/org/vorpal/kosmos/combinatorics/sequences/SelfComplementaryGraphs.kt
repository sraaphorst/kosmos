package org.vorpal.kosmos.combinatorics.sequences

import org.vorpal.kosmos.combinatorics.Factorial
import org.vorpal.kosmos.frameworks.sequence.CachedClosedForm
import org.vorpal.kosmos.frameworks.sequence.CachedClosedFormImplementation
import java.math.BigInteger

/**
 * **Self-complementary graphs** — OEIS A000171.
 *
 * Number of *unlabeled* graphs on n vertices (i.e. graphs up to isomorphism) that are isomorphic
 * to their complement.
 *
 * A self-complementary graph has exactly half of the n(n−1)/2 possible edges, so there are none
 * unless n ≡ 0 or 1 (mod 4).
 *
 * ### Closed form
 *
 * Write n = 4m + ε with ε ∈ {0, 1}. Counting orbits (Burnside / Pólya) gives a sum over the
 * partitions λ = (λ₁, …, λᵣ) of m:
 * ```
 * Sₙ = Σ_λ 2^{c(λ)} / z(λ)
 *
 * c(λ) = 2m + εr + 4 · Σ_{i<j} gcd(λᵢ, λⱼ)
 * z(λ) = Πₐ (4a)^{mₐ} · mₐ!                  mₐ = multiplicity of the part a in λ
 * ```
 *
 * A permutation maps some graph to its complement exactly when all of its cycles on the *pairs* of
 * vertices have even length, which means that its vertex cycles have lengths 4λᵢ, plus one fixed
 * point if n is odd. Then `c(λ)` is its number of pair cycles, each contributing a free choice of
 * two, and `z(λ)` is the size of its centralizer. Individual terms need not be integers.
 *
 * Examples:
 * ```
 * n : 0, 1, 2, 3, 4, 5, 6, 7, 8, 9
 * S : 1, 1, 0, 0, 1, 2, 0, 0, 10, 36
 * ```
 *
 * Reference: R. C. Read, *On the number of self-complementary graphs and digraphs*,
 * J. London Math. Soc. 38 (1963), 99–104.
 */
object SelfComplementaryGraphs :
    CachedClosedForm<BigInteger> by SelfComplementaryClosedForm

private object SelfComplementaryClosedForm : CachedClosedFormImplementation<BigInteger>() {
    override fun closedFormCalculator(n: Int): BigInteger = when {
        n < 0 || n % 4 > 1 -> BigInteger.ZERO
        else -> {
            val m = n / 4
            val hasFixedPoint = n % 4 == 1

            // Every z(λ) divides (4m)!, so sum over that common denominator to stay in the integers.
            val denominator = Factorial(4 * m)
            val numerator = partitions(m, m).fold(BigInteger.ZERO) { acc, parts ->
                acc + denominator / centralizerSize(parts) * BigInteger.TWO.pow(pairCycles(parts, hasFixedPoint))
            }
            numerator / denominator
        }
    }

    /** The partitions of [n] into parts of size at most [maxPart], each in nonincreasing order. */
    private fun partitions(n: Int, maxPart: Int): Sequence<List<Int>> =
        if (n == 0) sequenceOf(emptyList())
        else (1..minOf(n, maxPart)).asSequence().flatMap { part ->
            partitions(n - part, part).map { rest -> listOf(part) + rest }
        }

    private fun pairCycles(parts: List<Int>, hasFixedPoint: Boolean): Int {
        val withinCycles = 2 * parts.sum()
        val withFixedPoint = if (hasFixedPoint) parts.size else 0
        val betweenCycles = parts.indices.sumOf { j -> (0 until j).sumOf { i -> 4 * gcd(parts[i], parts[j]) } }
        return withinCycles + withFixedPoint + betweenCycles
    }

    private fun centralizerSize(parts: List<Int>): BigInteger =
        parts.groupingBy { it }.eachCount().entries.fold(BigInteger.ONE) { acc, (part, multiplicity) ->
            acc * BigInteger.valueOf(4L * part).pow(multiplicity) * Factorial(multiplicity)
        }

    private tailrec fun gcd(a: Int, b: Int): Int =
        if (b == 0) a else gcd(b, a % b)
}
