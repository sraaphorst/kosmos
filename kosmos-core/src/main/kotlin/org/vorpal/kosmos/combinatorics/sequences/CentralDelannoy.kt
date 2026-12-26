package org.vorpal.kosmos.combinatorics.sequences

import org.vorpal.kosmos.combinatorics.arrays.Delannoy
import org.vorpal.kosmos.frameworks.sequence.CachedClosedForm
import org.vorpal.kosmos.frameworks.sequence.CachedClosedFormImplementation
import org.vorpal.kosmos.frameworks.sequence.CachedRecurrence
import org.vorpal.kosmos.frameworks.sequence.CachedRecurrenceImplementation
import java.math.BigInteger

/**
 * **Central Delannoy numbers** Dₙ = D(n, n).
 *
 * Counts the number of lattice paths from `(0, 0)` to `(n, n)` using
 * only the steps:
 *
 * - East `(1, 0)`
 * - North `(0, 1)`
 * - Diagonal `(1, 1)`
 *
 * These correspond to the diagonal entries of the [Delannoy] array,
 * i.e. `Dₙ = D(n, n)`.
 *
 * ---
 *
 * ### Recurrence
 * ```
 * D₀ = 1
 * D₁ = 3
 * n·Dₙ = 3(2n − 1)·Dₙ₋₁ − (n − 1)·Dₙ₋₂   for n ≥ 2
 * ```
 *
 * This is the three-term recurrence of the Legendre polynomials evaluated at 3, since `Dₙ = Pₙ(3)`.
 * The division by `n` is always exact.
 *
 * ---
 *
 * ### Closed form
 * ```
 * Dₙ = Σₖ₌₀ⁿ C(n, k)² · 2ᵏ
 * ```
 *
 * where `C(a, b)` denotes the binomial coefficient.
 *
 * Equivalently:
 * ```
 * Dₙ = D(n, n)
 * ```
 * as computed by the full [Delannoy] array.
 *
 * ---
 *
 * ### First values
 * ```
 * n : 0, 1, 2, 3, 4, 5, 6, 7, 8
 * Dₙ : 1, 3, 13, 63, 321, 1683, 8989, 48639, 265729
 * ```
 *
 * OEIS [A001850](https://oeis.org/A001850)
 *
 * ---
 *
 * ### Asymptotic growth
 * \[
 * Dₙ ∼ c · (3 + 2√2)ⁿ / √n,
 * \quad c = 1/√(4π(3√2 − 4)) ≈ 0.5727
 * \]
 *
 * ---
 *
 * ### Related
 * - [Delannoy] — general 2D array D(m, n)
 * - [org.vorpal.kosmos.combinatorics.arrays.Pascal] triangle — binomial coefficients
 * - [org.vorpal.kosmos.combinatorics.arrays.Trinomial] triangle — 3-term analog
 * - [Catalan]
 * - [Motzkin]
 * - [Schroder]
 *
 * ---
 *
 * ### References
 * - Riordan, *Combinatorial Identities* (1968), § 3.7
 * - Comtet, *Advanced Combinatorics* (1974), § 3.6
 * - OEIS [A001850](https://oeis.org/A001850)
 */
object CentralDelannoy :
    CachedRecurrence<BigInteger> by CentralDelannoyRecurrence,
    CachedClosedForm<BigInteger> by CentralDelannoyClosedForm

private object CentralDelannoyRecurrence : CachedRecurrenceImplementation<BigInteger>() {
    override fun recursiveCalculator(n: Int): BigInteger = when {
        n < 0 -> BigInteger.ZERO
        n == 0 -> BigInteger.ONE
        n == 1 -> BigInteger.valueOf(3L)
        else -> (BigInteger.valueOf(3L * (2L * n - 1L)) * this(n - 1) -
                BigInteger.valueOf(n - 1L) * this(n - 2)) / n.toBigInteger()
    }
}

private object CentralDelannoyClosedForm : CachedClosedFormImplementation<BigInteger>() {
    override fun closedFormCalculator(n: Int): BigInteger =
        Delannoy(n, n)
}
