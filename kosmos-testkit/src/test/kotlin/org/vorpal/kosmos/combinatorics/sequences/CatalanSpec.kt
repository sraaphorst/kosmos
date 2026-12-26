package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Catalan], checking the recurrence and the closed form independently against
 * the known values (OEIS A000108), and then against each other.
 */
class CatalanSpec : FunSpec({
    lawTests(lawGraph("Catalan numbers") {
        val expected = listOf(
            1, 1, 2, 5, 14, 42, 132, 429, 1430, 4862, 16796, 58786, 208012, 742900, 2674440, 9694845
        ).map(Int::toBigInteger)

        local("recurrence matches the first known values") {
            expected.indices.map(Catalan::recursiveTerm) shouldBe expected
        }

        local("closed form matches the first known values") {
            expected.indices.map(Catalan::closedForm) shouldBe expected
        }

        local("recurrence agrees with the closed form for n <= 100") {
            (0..100).forEach { n ->
                Catalan.recursiveTerm(n) shouldBe Catalan.closedForm(n)
            }
        }

        local("iterator produces correct prefix of sequence") {
            Catalan.take(expected.size).toList() shouldBe expected
        }
    })
})
