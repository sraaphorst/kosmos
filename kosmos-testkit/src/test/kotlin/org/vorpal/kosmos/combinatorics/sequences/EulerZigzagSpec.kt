package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.combinatorics.Binomial
import org.vorpal.kosmos.combinatorics.arrays.Entringer
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [EulerZigzag] (OEIS A000111) and the signed [EulerNumbers] derived from it.
 */
class EulerZigzagSpec : FunSpec({
    lawTests(lawGraph("Euler zigzag and Euler numbers") {
        val zigzag = listOf(1, 1, 1, 2, 5, 16, 61, 272, 1385, 7936, 50521, 353792, 2702765)
            .map(Int::toBigInteger)

        local("zigzag numbers match the first known values") {
            zigzag.indices.map(EulerZigzag::recursiveTerm) shouldBe zigzag
        }

        local("2 A(n+1) = sum of C(n, k) A(k) A(n-k) for n >= 1") {
            (1..30).forEach { n ->
                BigInteger.TWO * EulerZigzag(n + 1) shouldBe (0..n).fold(BigInteger.ZERO) { acc, k ->
                    acc + Binomial(n, k) * EulerZigzag(k) * EulerZigzag(n - k)
                }
            }
        }

        local("row n of the Entringer triangle sums to A(n+1)") {
            (0..20).forEach { n ->
                Entringer.row(n).fold(BigInteger.ZERO, BigInteger::add) shouldBe EulerZigzag(n + 1)
            }
        }

        local("signed Euler numbers match the first known values") {
            val expected = listOf(1, 0, -1, 0, 5, 0, -61, 0, 1385, 0, -50521).map(Int::toBigInteger)
            expected.indices.map(EulerNumbers::recursiveTerm) shouldBe expected
        }

        local("sec x cos x = 1: sum of C(2n, 2k) E(2k) = 0 for n >= 1") {
            (1..15).forEach { n ->
                (0..n).fold(BigInteger.ZERO) { acc, k ->
                    acc + Binomial(2 * n, 2 * k) * EulerNumbers(2 * k)
                } shouldBe BigInteger.ZERO
            }
        }
    })
})
