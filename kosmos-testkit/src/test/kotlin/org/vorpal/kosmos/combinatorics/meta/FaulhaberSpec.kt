package org.vorpal.kosmos.combinatorics.meta

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.math.BigInteger
import org.vorpal.kosmos.core.rational.Rational
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [Faulhaber], checking it against direct summation.
 */
class FaulhaberSpec : FunSpec({
    lawTests(lawGraph("Faulhaber power sums") {
        local("S_p(n) equals 1^p + ... + n^p, including p = 0") {
            for (p in 0..8)
                for (n in 0..12) {
                    val direct = (1..n).fold(BigInteger.ZERO) { acc, k -> acc + k.toBigInteger().pow(p) }
                    Faulhaber(p, n) shouldBe Rational.of(direct)
                }
        }
    })
})
