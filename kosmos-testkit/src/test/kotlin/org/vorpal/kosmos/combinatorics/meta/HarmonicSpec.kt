package org.vorpal.kosmos.combinatorics.meta

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.core.rational.Rational
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Harmonic] (OEIS A001008 / A002805).
 */
class HarmonicSpec : FunSpec({
    lawTests(lawGraph("harmonic numbers") {
        val expected = listOf(
            Rational.ZERO, Rational.ONE, Rational.of(3, 2), Rational.of(11, 6), Rational.of(25, 12), Rational.of(137, 60)
        )

        local("recurrence matches the first known values") {
            expected.indices.map(Harmonic::recursiveTerm) shouldBe expected
        }

        local("closed form matches the first known values") {
            expected.indices.map(Harmonic::closedForm) shouldBe expected
        }

        local("recurrence agrees with the closed form for n <= 50") {
            (0..50).forEach { n -> Harmonic.recursiveTerm(n) shouldBe Harmonic.closedForm(n) }
        }
    })
})
