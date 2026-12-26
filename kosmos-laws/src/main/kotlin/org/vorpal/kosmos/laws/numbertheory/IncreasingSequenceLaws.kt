package org.vorpal.kosmos.laws.numbertheory

import io.kotest.property.Arb
import org.vorpal.kosmos.laws.LawBinding
import org.vorpal.kosmos.laws.LawNode
import org.vorpal.kosmos.laws.LawSuite
import org.vorpal.kosmos.laws.TestingLaw
import org.vorpal.kosmos.laws.asNodes
import org.vorpal.kosmos.laws.lawCheck
import org.vorpal.kosmos.laws.lawCheckAll
import org.vorpal.kosmos.numbertheory.dispersion.IncreasingSequence
import java.math.BigInteger

/**
 * Laws of an [IncreasingSequence] `s : ℕ⁺ → ℕ⁺`:
 * - strictly increasing: `0 < s(n) < s(n + 1)`
 * - counting: `count(s(n)) = n`, and `s(count(x)) ≤ x < s(count(x) + 1)`
 * - membership: `x ∈ s ⇔ s(count(x)) = x`
 * - complement: `complementNth(x − count(x)) = x` for every `x ∉ s`
 *
 * [arb] generates positive integers, used both as indices and as values.
 */
class IncreasingSequenceLaws(
    label: String,
    private val s: IncreasingSequence,
    private val arb: Arb<BigInteger>
) : LawSuite {
    override val name = "IncreasingSequence ($label)"

    override val binding = LawBinding.of(this, s, arb)

    override fun children(): List<LawNode> = listOf(
        TestingLaw.named("strictly increasing") {
            lawCheckAll(arb) { n ->
                val current = s.nth(n)
                val next = s.nth(n + BigInteger.ONE)
                lawCheck(current.signum() > 0 && current < next) { "s($n) = $current, s($n + 1) = $next" }
            }
        },
        TestingLaw.named("count inverts nth") {
            lawCheckAll(arb) { n ->
                val count = s.count(s.nth(n))
                lawCheck(count == n) { "count(s($n)) = $count (expected: $n)" }
            }
        },
        TestingLaw.named("count is the number of terms that are at most x") {
            lawCheckAll(arb) { x ->
                val n = s.count(x)
                val next = s.nth(n + BigInteger.ONE)
                lawCheck((n.signum() == 0 || s.nth(n) <= x) && x < next) { "count($x) = $n, but s($n + 1) = $next" }
            }
        },
        TestingLaw.named("membership agrees with count and nth") {
            lawCheckAll(arb) { x ->
                val n = s.count(x)
                val expected = n.signum() > 0 && s.nth(n) == x
                lawCheck((x in s) == expected) { "($x in s) should be $expected" }
                val term = s.nth(x)
                lawCheck(term in s) { "s($x) = $term should be in s" }
            }
        },
        TestingLaw.named("complementNth inverts x - count(x) off the sequence") {
            lawCheckAll(arb) { x ->
                if (x !in s) {
                    val r = x - s.count(x)
                    val found = s.complementNth(r)
                    lawCheck(found == x) { "complementNth($r) = $found (expected: $x)" }
                }
            }
        }
    ).asNodes()
}
