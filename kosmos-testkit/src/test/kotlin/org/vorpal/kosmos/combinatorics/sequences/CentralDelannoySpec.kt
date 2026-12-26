package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.combinatorics.Binomial
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [CentralDelannoy] (OEIS A001850).
 */
class CentralDelannoySpec : FunSpec({
    lawTests(lawGraph("central Delannoy numbers") {
        val expected = listOf(1, 3, 13, 63, 321, 1683, 8989, 48639, 265729, 1462563, 8097453)
            .map(Int::toBigInteger)

        local("recurrence matches the first known values") {
            expected.indices.map(CentralDelannoy::recursiveTerm) shouldBe expected
        }

        local("closed form matches the first known values") {
            expected.indices.map(CentralDelannoy::closedForm) shouldBe expected
        }

        local("recurrence agrees with the diagonal of the Delannoy array for n <= 50") {
            (0..50).forEach { n -> CentralDelannoy.recursiveTerm(n) shouldBe CentralDelannoy.closedForm(n) }
        }

        local("D(n) = sum of C(n, k)^2 2^k") {
            (0..30).forEach { n ->
                CentralDelannoy(n) shouldBe (0..n).fold(BigInteger.ZERO) { acc, k ->
                    acc + Binomial(n, k).pow(2) * BigInteger.TWO.pow(k)
                }
            }
        }
    })
})
