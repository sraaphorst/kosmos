package org.vorpal.kosmos.numbertheory.dispersion

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.laws.numbertheory.IncreasingSequenceLaws
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local
import java.math.BigInteger

/** Tests for [IncreasingSequence] and its instances in [IncreasingSequences]. */
class IncreasingSequenceSpec : FunSpec({
    fun big(vararg xs: Int): List<BigInteger> = xs.map(Int::toBigInteger)
    fun arb(max: Int): Arb<BigInteger> = Arb.int(1..max).map(Int::toBigInteger)

    val doubles = IncreasingSequences.multiples(BigInteger.TWO)
    val successor = IncreasingSequences.shift(BigInteger.ONE)

    lawTests(lawGraph("increasing sequences") {
        suite(IncreasingSequenceLaws("2n", doubles, arb(1_000_000)))
        suite(IncreasingSequenceLaws("n + 1", successor, arb(1_000_000)))
        suite(IncreasingSequenceLaws("n + 5", IncreasingSequences.shift(5.toBigInteger()), arb(20)))
        suite(IncreasingSequenceLaws("upper Wythoff", IncreasingSequences.UpperWythoff, arb(1_000_000)))
        suite(IncreasingSequenceLaws("Wythoff shift", IncreasingSequences.WythoffShift, arb(1_000_000)))
        suite(IncreasingSequenceLaws("nearest to n·phi", IncreasingSequences.NearestPhiMultiple, arb(1_000_000)))
        suite(IncreasingSequenceLaws("primes", IncreasingSequences.Primes, arb(2_000)))
        suite(IncreasingSequenceLaws("composites", IncreasingSequences.Composites, arb(2_000)))

        local("the instances start with their known values") {
            doubles.asSequence().take(5).toList() shouldBe big(2, 4, 6, 8, 10)
            successor.asSequence().take(5).toList() shouldBe big(2, 3, 4, 5, 6)
            IncreasingSequences.UpperWythoff.asSequence().take(10).toList() shouldBe
                big(2, 5, 7, 10, 13, 15, 18, 20, 23, 26)
            IncreasingSequences.WythoffShift.asSequence().take(10).toList() shouldBe
                big(2, 3, 5, 7, 8, 10, 11, 13, 15, 16)
            IncreasingSequences.NearestPhiMultiple.asSequence().take(10).toList() shouldBe
                big(2, 3, 5, 6, 8, 10, 11, 13, 15, 16)
            IncreasingSequences.Primes.asSequence().take(10).toList() shouldBe
                big(2, 3, 5, 7, 11, 13, 17, 19, 23, 29)
            IncreasingSequences.Composites.asSequence().take(10).toList() shouldBe
                big(4, 6, 8, 9, 10, 12, 14, 15, 16, 18)
        }

        local("the complement of the upper Wythoff sequence is the lower one") {
            IncreasingSequences.UpperWythoff.complement().take(10).toList() shouldBe
                big(1, 3, 4, 6, 8, 9, 11, 12, 14, 16)
        }

        local("the nth terms of the lower and upper Wythoff sequences differ by n") {
            val s = IncreasingSequences.UpperWythoff
            (1..200).map(Int::toBigInteger).forEach { n -> s.nth(n) - s.complementNth(n) shouldBe n }
        }

        local("complement agrees with complementNth") {
            listOf(
                doubles, IncreasingSequences.UpperWythoff, IncreasingSequences.WythoffShift,
                IncreasingSequences.NearestPhiMultiple, IncreasingSequences.Primes, IncreasingSequences.Composites
            ).forEach { s ->
                s.complement().take(200).toList() shouldBe (1..200).map { s.complementNth(it.toBigInteger()) }
            }
        }

        local("a finite complement ends, and asking past its end throws") {
            val s = IncreasingSequences.shift(3.toBigInteger())
            s.complement().toList() shouldBe big(1, 2, 3)
            s.complementNth(3.toBigInteger()) shouldBe 3.toBigInteger()
            shouldThrow<IllegalArgumentException> { s.complementNth(4.toBigInteger()) }
        }

        local("primes and composites agree with a sieve") {
            val limit = 5_000
            val composite = BooleanArray(limit + 1)
            for (i in 2..limit) for (j in i * 2..limit step i) composite[j] = true
            val primes = (2..limit).filterNot { composite[it] }

            for (x in 1..limit) {
                val pi = primes.binarySearch(x).let { if (it >= 0) it + 1 else -it - 1 }
                IncreasingSequences.Primes.count(x.toBigInteger()) shouldBe pi.toBigInteger()
                (x.toBigInteger() in IncreasingSequences.Composites) shouldBe composite[x]
            }
        }

        local("values that are not positive are never counted, and indices that are not positive throw") {
            listOf(
                doubles, successor, IncreasingSequences.UpperWythoff, IncreasingSequences.WythoffShift,
                IncreasingSequences.NearestPhiMultiple, IncreasingSequences.Primes, IncreasingSequences.Composites
            ).forEach { s ->
                listOf(BigInteger.ZERO, (-7).toBigInteger()).forEach { x ->
                    s.count(x) shouldBe BigInteger.ZERO
                    (x in s) shouldBe false
                    shouldThrow<IllegalArgumentException> { s.nth(x) }
                    shouldThrow<IllegalArgumentException> { s.complementNth(x) }
                }
            }
        }
    })
})
