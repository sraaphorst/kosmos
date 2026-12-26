package org.vorpal.kosmos.numbertheory.dispersion

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import org.vorpal.kosmos.combinatorics.sequences.Fibonacci
import org.vorpal.kosmos.combinatorics.sequences.Lucas
import org.vorpal.kosmos.functional.datastructures.Option
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.laws.numbertheory.DispersionLaws
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local
import java.math.BigInteger

/** Tests for [Dispersion]. */
class DispersionSpec : FunSpec({
    fun big(vararg xs: Int): List<BigInteger> = xs.map(Int::toBigInteger)
    fun arb(max: Int): Arb<BigInteger> = Arb.int(1..max).map(Int::toBigInteger)

    val doubles = Dispersion(IncreasingSequences.multiples(BigInteger.TWO))
    val successor = Dispersion(IncreasingSequences.shift(BigInteger.ONE))
    val shiftByThree = Dispersion(IncreasingSequences.shift(3.toBigInteger()))
    val upperWythoff = Dispersion(IncreasingSequences.UpperWythoff)
    val wythoff = Dispersions.Wythoff
    val stolarsky = Dispersions.Stolarsky
    val primes = Dispersions.Primes
    val composites = Dispersion(IncreasingSequences.Composites)

    lawTests(lawGraph("dispersions") {
        suite(DispersionLaws("2n", doubles, arb(60), Arb.int(0..20), arb(1_000_000)))
        suite(DispersionLaws("n + 1", successor, arb(1), Arb.int(0..50), arb(500)))
        suite(DispersionLaws("n + 3", shiftByThree, arb(3), Arb.int(0..50), arb(500)))
        suite(DispersionLaws("upper Wythoff", upperWythoff, arb(60), Arb.int(0..15), arb(1_000_000)))
        suite(DispersionLaws("Wythoff array", wythoff, arb(60), Arb.int(0..30), arb(1_000_000)))
        suite(DispersionLaws("Stolarsky array", stolarsky, arb(60), Arb.int(0..30), arb(1_000_000)))
        suite(DispersionLaws("primes", primes, arb(12), Arb.int(0..3), arb(5_000)))
        suite(DispersionLaws("composites", composites, arb(30), Arb.int(0..8), arb(5_000)))

        local("the Wythoff and Stolarsky arrays have their known rows") {
            fun rows(d: Dispersion) = (1..5).map { d.row(it.toBigInteger()).take(6).toList() }

            rows(wythoff) shouldBe listOf(
                big(1, 2, 3, 5, 8, 13),
                big(4, 7, 11, 18, 29, 47),
                big(6, 10, 16, 26, 42, 68),
                big(9, 15, 24, 39, 63, 102),
                big(12, 20, 32, 52, 84, 136)
            )
            rows(stolarsky) shouldBe listOf(
                big(1, 2, 3, 5, 8, 13),
                big(4, 6, 10, 16, 26, 42),
                big(7, 11, 18, 29, 47, 76),
                big(9, 15, 24, 39, 63, 102),
                big(12, 19, 31, 50, 81, 131)
            )
        }

        local("in the Wythoff and Stolarsky arrays, each term is the sum of the previous two in its row") {
            listOf(wythoff, stolarsky).forEach { d ->
                (1..100).forEach { r ->
                    d.row(r.toBigInteger()).take(40).toList().windowed(3).forEach { (a, b, c) -> c shouldBe a + b }
                }
            }
        }

        local("the first two rows of the Wythoff array are Fibonacci and Lucas numbers") {
            (0..50).forEach { c ->
                wythoff.at(BigInteger.ONE, c) shouldBe Fibonacci(c + 2)
                wythoff.at(BigInteger.TWO, c) shouldBe Lucas(c + 3)
            }
        }

        local("the Wythoff array shifts Zeckendorf representations") {
            // The indices k >= 2 of the Fibonacci numbers in the representation of x, largest first.
            fun zeckendorf(x: BigInteger): List<Int> {
                val indices = mutableListOf<Int>()
                var rest = x
                for (k in 40 downTo 2)
                    if (Fibonacci(k) <= rest) {
                        indices += k
                        rest -= Fibonacci(k)
                    }
                return indices
            }

            (1..2_000).map(Int::toBigInteger).forEach { x ->
                val indices = zeckendorf(x)
                zeckendorf(wythoff.s.nth(x)) shouldBe indices.map { it + 1 }
                wythoff.position(x).column shouldBe indices.last() - 2
            }
        }

        local("the rows of the upper Wythoff dispersion take every second term of a Fibonacci-type sequence") {
            (1..100).forEach { r ->
                upperWythoff.row(r.toBigInteger()).take(20).toList().windowed(3).forEach { (a, b, c) ->
                    // If x, y, x + y, x + 2y, 2x + 3y are consecutive, then 2x + 3y = 3(x + y) - x.
                    c shouldBe 3.toBigInteger() * b - a
                }
            }
        }

        local("the prime table has its known rows") {
            val rows = listOf(
                big(1, 2, 3, 5, 11, 31, 127, 709, 5381),
                big(4, 7, 17, 59, 277, 1787, 15299),
                big(6, 13, 41, 179),
                big(8, 19, 67, 331),
                big(9, 23, 83, 431)
            )
            rows.forEachIndexed { i, row ->
                primes.row((i + 1).toBigInteger()).take(row.size).toList() shouldBe row
            }
        }

        local("the column of n in the prime table is its order of primeness") {
            // OEIS A049076: the order of primeness of the nth prime.
            val expected = listOf(1, 2, 3, 1, 4, 1, 2, 1, 1, 1, 5)
            IncreasingSequences.Primes.asSequence().take(expected.size).toList()
                .map { primes.position(it).column } shouldBe expected
        }

        local("the numbers in column k or later of the prime table are the k-fold prime-indexed primes") {
            fun orderAtLeast(k: Int, limit: Int) =
                (1..limit).filter { primes.position(it.toBigInteger()).column >= k }

            orderAtLeast(2, 109) shouldBe listOf(3, 5, 11, 17, 31, 41, 59, 67, 83, 109)
            orderAtLeast(3, 599) shouldBe listOf(5, 11, 31, 59, 127, 179, 277, 331, 431, 599)
        }

        local("in the dispersion of 2n, x = 2^c (2r - 1)") {
            (1..500).forEach { x ->
                val (r, c) = doubles.position(x.toBigInteger())
                c shouldBe x.countTrailingZeroBits()
                r shouldBe ((x shr c) / 2 + 1).toBigInteger()
            }
        }

        local("n + 1 gives a single row") {
            successor.rowCount shouldBe Option.Some(BigInteger.ONE)
            successor.row(BigInteger.ONE).take(5).toList() shouldBe big(1, 2, 3, 4, 5)
            successor.column(4).toList() shouldBe big(5)
            shouldThrow<IllegalArgumentException> { successor.at(BigInteger.TWO, 0) }
            shouldThrow<IllegalArgumentException> { successor.row(BigInteger.TWO) }
        }

        local("antidiagonals run down from the first row") {
            // D(1,0); D(1,1), D(2,0); D(1,2), D(2,1), D(3,0); ...
            doubles.antidiagonals().take(10).toList() shouldBe big(1, 2, 3, 4, 6, 5, 8, 12, 10, 7)
        }

        local("antidiagonals reach every positive integer once") {
            // Every x <= limit lies on antidiagonal row + column - 1, so finitely many of them are enough.
            listOf(doubles, wythoff, stolarsky, upperWythoff, composites).forEach { d ->
                val limit = 40
                val last = (1..limit).maxOf { x ->
                    val (r, c) = d.position(x.toBigInteger())
                    r.intValueExact() + c
                }
                val visited = d.antidiagonals().take(last * (last + 1) / 2).toList()
                visited.toSet().size shouldBe visited.size
                visited.filter { it <= limit.toBigInteger() }.sorted() shouldBe (1..limit).map(Int::toBigInteger)
            }
        }

        local("antidiagonals continue when there are finitely many rows") {
            successor.antidiagonals().take(6).toList() shouldBe big(1, 2, 3, 4, 5, 6)
            shiftByThree.antidiagonals().take(9).toList() shouldBe big(1, 4, 2, 7, 5, 3, 10, 8, 6)
        }

        local("invalid arguments are rejected") {
            shouldThrow<IllegalArgumentException> { doubles.at(BigInteger.ZERO, 0) }
            shouldThrow<IllegalArgumentException> { doubles.at(BigInteger.ONE, -1) }
            shouldThrow<IllegalArgumentException> { doubles.column(-1) }
            shouldThrow<IllegalArgumentException> { doubles.position(BigInteger.ZERO) }
        }

        local("a sequence containing 1 has no dispersion") {
            val identity = object : IncreasingSequence {
                override val complementSize = Option.Some(BigInteger.ZERO)
                override fun nth(n: BigInteger) = n
                override fun count(x: BigInteger) = x.max(BigInteger.ZERO)
            }
            shouldThrow<IllegalArgumentException> { Dispersion(identity) }
        }
    })
})
