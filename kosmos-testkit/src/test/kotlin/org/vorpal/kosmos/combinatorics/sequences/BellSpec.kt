package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.combinatorics.Binomial
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Bell] (OEIS A000110).
 */
class BellSpec : FunSpec({
    lawTests(lawGraph("Bell numbers") {
        val expected = listOf(1, 1, 2, 5, 15, 52, 203, 877, 4140, 21147, 115975, 678570, 4213597)
            .map(Int::toBigInteger)

        local("recurrence matches the first known values") {
            expected.indices.map(Bell::recursiveTerm) shouldBe expected
        }

        local("closed form matches the first known values") {
            expected.indices.map(Bell::closedForm) shouldBe expected
        }

        local("recurrence agrees with the closed form for n <= 50") {
            (0..50).forEach { n -> Bell.recursiveTerm(n) shouldBe Bell.closedForm(n) }
        }

        local("B(n+1) = sum of C(n, k) B(k)") {
            (0..30).forEach { n ->
                Bell(n + 1) shouldBe (0..n).fold(BigInteger.ZERO) { acc, k -> acc + Binomial(n, k) * Bell(k) }
            }
        }
    })
})
