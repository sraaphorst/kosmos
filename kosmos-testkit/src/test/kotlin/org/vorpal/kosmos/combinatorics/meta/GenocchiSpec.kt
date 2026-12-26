package org.vorpal.kosmos.combinatorics.meta

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.core.rational.Rational
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Genocchi] (OEIS A036968, signed).
 */
class GenocchiSpec : FunSpec({
    lawTests(lawGraph("Genocchi numbers") {
        local("matches the first known values") {
            val expected = listOf(0, 1, -1, 0, 1, 0, -3, 0, 17, 0, -155, 0, 2073).map { Rational.of(it) }
            expected.indices.map(Genocchi::closedForm) shouldBe expected
        }
    })
})
