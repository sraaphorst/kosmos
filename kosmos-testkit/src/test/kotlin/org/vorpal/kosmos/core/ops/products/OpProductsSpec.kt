package org.vorpal.kosmos.core.ops.products

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.core.Symbols
import org.vorpal.kosmos.core.ops.BinOp
import org.vorpal.kosmos.core.ops.Endo
import org.vorpal.kosmos.core.ops.LeftAction
import org.vorpal.kosmos.core.ops.RightAction
import org.vorpal.kosmos.core.ops.TernOp
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Tests for the componentwise products of ops.
 *
 * Each uses noncommutative ops on two different types, so that swapping the components or the
 * order of the arguments would be detected.
 */
class OpProductsSpec : FunSpec({
    lawTests(lawGraph("products of ops") {
        local("Endos") {
            val negate = Endo<Int>("n") { -it }
            val reverse = Endo<String>("r") { it.reversed() }

            val product = Endos.product(negate, reverse)
            product(3 to "abc") shouldBe (-3 to "cba")
            product.symbol shouldBe "n${Symbols.TIMES}r"
            Endos.double(negate)(1 to 2) shouldBe (-1 to -2)
        }

        local("BinOps") {
            val minus = BinOp<Int>("-") { a, b -> a - b }
            val concat = BinOp<String>("+") { a, b -> a + b }

            val product = BinOps.product(minus, concat)
            product(5 to "a", 3 to "b") shouldBe (2 to "ab")
            product.symbol shouldBe "-${Symbols.TIMES}+"
            BinOps.double(minus)(5 to 1, 3 to 4) shouldBe (2 to -3)
        }

        local("TernOps") {
            val heap = TernOp<Int>("h") { a, b, c -> a - b + 2 * c }
            val concat = TernOp<String>("c") { a, b, c -> a + b + c }

            val product = TernOps.product(heap, concat)
            product(5 to "a", 3 to "b", 10 to "c") shouldBe (22 to "abc")
            product.symbol shouldBe "h${Symbols.TIMES}c"
            TernOps.double(heap)(1 to 2, 3 to 4, 5 to 6) shouldBe (8 to 10)
        }

        local("LeftActions") {
            val scale = LeftAction<Int, Int>("s") { r, m -> r * m }
            val repeat = LeftAction<Int, String>("r") { r, m -> m.repeat(r) }

            val product = LeftActions.product(scale, repeat)
            product(3, 4 to "ab") shouldBe (12 to "ababab")
            product.symbol shouldBe "s${Symbols.TIMES}r"
            LeftActions.double(scale)(2, 3 to 4) shouldBe (6 to 8)
        }

        local("RightActions") {
            val scale = RightAction<Int, Int>("s") { m, r -> m * r }
            val repeat = RightAction<String, Int>("r") { m, r -> m.repeat(r) }

            val product = RightActions.product(scale, repeat)
            product(4 to "ab", 3) shouldBe (12 to "ababab")
            product.symbol shouldBe "s${Symbols.TIMES}r"
            RightActions.double(scale)(3 to 4, 2) shouldBe (6 to 8)
        }
    })
})
