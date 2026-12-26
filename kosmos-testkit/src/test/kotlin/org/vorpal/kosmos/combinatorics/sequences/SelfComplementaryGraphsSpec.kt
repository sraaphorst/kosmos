package org.vorpal.kosmos.combinatorics.sequences

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Unit tests for [SelfComplementaryGraphs] (OEIS A000171).
 */
class SelfComplementaryGraphsSpec : FunSpec({
    lawTests(lawGraph("self-complementary graphs") {
        local("matches the known values for 1 <= n <= 20") {
            val expected = listOf<Long>(
                1, 0, 0, 1, 2, 0, 0, 10, 36, 0, 0, 720, 5600, 0, 0, 703760, 11220000, 0, 0, 9168331776
            ).map(Long::toBigInteger)
            (1..20).map(SelfComplementaryGraphs::closedForm) shouldBe expected
        }

        local("agrees with exhaustive enumeration up to isomorphism for n <= 5") {
            (0..5).forEach { n ->
                SelfComplementaryGraphs.closedForm(n) shouldBe countByEnumeration(n).toBigInteger()
            }
        }
    })
})

/** Represents each graph on n vertices as a bitmask of edges and counts the self-complementary classes. */
private fun countByEnumeration(n: Int): Int {
    val edges = (0 until n).flatMap { j -> (0 until j).map { i -> i to j } }
    val edgeIndex = edges.withIndex().associate { (idx, edge) -> edge to idx }
    val allEdges = (1 shl edges.size) - 1

    val edgePermutations = permutations((0 until n).toList()).map { p ->
        edges.map { (i, j) -> edgeIndex.getValue(minOf(p[i], p[j]) to maxOf(p[i], p[j])) }
    }

    fun canonical(graph: Int): Int = edgePermutations.minOf { p ->
        p.indices.fold(0) { acc, e -> if (graph shr e and 1 == 1) acc or (1 shl p[e]) else acc }
    }

    return (0..allEdges)
        .filter { graph -> canonical(graph) == graph }
        .count { graph -> canonical(allEdges xor graph) == graph }
}

private fun permutations(xs: List<Int>): List<List<Int>> =
    if (xs.isEmpty()) listOf(emptyList())
    else xs.flatMap { x -> permutations(xs - x).map { listOf(x) + it } }
