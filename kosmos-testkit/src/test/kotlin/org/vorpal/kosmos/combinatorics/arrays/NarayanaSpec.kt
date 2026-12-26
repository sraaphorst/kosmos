package org.vorpal.kosmos.combinatorics.arrays

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.combinatorics.sequences.Catalan
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Narayana] (OEIS A001263).
 */
class NarayanaSpec : FunSpec({
    lawTests(lawGraph("Narayana numbers") {
        local("recurrence matches the first known rows") {
            val expected = listOf(
                listOf(1),
                listOf(1, 1),
                listOf(1, 3, 1),
                listOf(1, 6, 6, 1),
                listOf(1, 10, 20, 10, 1),
                listOf(1, 15, 50, 50, 15, 1)
            ).map { row -> row.map(Int::toBigInteger) }

            expected.forEachIndexed { i, row ->
                (1..i + 1).map { k -> Narayana(i + 1, k) } shouldBe row
            }
        }

        local("recurrence agrees with the closed form, including outside the triangle") {
            for (n in -1..25)
                for (k in -1..n + 2)
                    Narayana(n, k) shouldBe Narayana.closedForm(n, k)
        }

        local("row n sums to the nth Catalan number for n >= 1") {
            (1..25).forEach { n ->
                Narayana.row(n).fold(BigInteger.ZERO, BigInteger::add) shouldBe Catalan(n)
            }
        }
    })
})
