package org.vorpal.kosmos.core.ops

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.algebra.structures.instances.ArbInteger
import org.vorpal.kosmos.laws.lawCheckAll
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local
import java.math.BigInteger

/**
 * Tests for [Endo]: composition order, and that composition stays within [Endo].
 */
class EndoSpec : FunSpec({
    lawTests(lawGraph("Endo") {
        // These do not commute, so they distinguish the two composition orders.
        val addOne = Endo<BigInteger>("s") { it + BigInteger.ONE }
        val double = Endo<BigInteger>("d") { it * BigInteger.TWO }

        local("andThen applies the receiver first") {
            // The declared type is part of the test: composing two endos must give an Endo.
            val composed: Endo<BigInteger> = addOne andThen double
            lawCheckAll(ArbInteger.small) { a -> composed(a) shouldBe (a + BigInteger.ONE) * BigInteger.TWO }
        }

        local("compose applies the argument first") {
            val composed: Endo<BigInteger> = addOne compose double
            lawCheckAll(ArbInteger.small) { a -> composed(a) shouldBe a * BigInteger.TWO + BigInteger.ONE }
        }

        local("composition with a general UnaryOp still works in both directions") {
            val show = UnaryOp<BigInteger, String> { it.toString() }
            val parse = UnaryOp<String, BigInteger> { it.toBigInteger() }

            (addOne andThen show)(BigInteger.TWO) shouldBe "3"
            (addOne compose parse)("2") shouldBe 3.toBigInteger()
        }

        local("composition is labelled in the usual order, (g∘f)(a) = g(f(a))") {
            (addOne andThen double).symbol shouldBe "d∘s"
            (addOne compose double).symbol shouldBe "s∘d"

            val asUnary: UnaryOp<BigInteger, BigInteger> = addOne
            (asUnary andThen double).symbol shouldBe "d∘s"
            (asUnary compose double).symbol shouldBe "s∘d"
        }

        local("fixing the scalar of an action gives an Endo") {
            val scale = LeftAction<BigInteger, BigInteger> { r, m -> r * m }
            val triple: Endo<BigInteger> = scale.toEndo(3.toBigInteger())
            triple(5.toBigInteger()) shouldBe 15.toBigInteger()
        }
    })
})
