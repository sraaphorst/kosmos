package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Schroder], the large Schröder numbers (OEIS A006318).
 */
class SchroderSpec : FunSpec({
    lawTests(lawGraph("large Schroder numbers") {
        val expected = listOf(1, 2, 6, 22, 90, 394, 1806, 8558, 41586, 206098).map(Int::toBigInteger)

        local("matches the first known values") {
            expected.indices.map(Schroder::recursiveTerm) shouldBe expected
        }

        local("S(n) = S(n-1) + sum of S(k) S(n-1-k)") {
            (1..40).forEach { n ->
                Schroder(n) shouldBe (0 until n).fold(Schroder(n - 1)) { acc: BigInteger, k ->
                    acc + Schroder(k) * Schroder(n - 1 - k)
                }
            }
        }
    })
})
