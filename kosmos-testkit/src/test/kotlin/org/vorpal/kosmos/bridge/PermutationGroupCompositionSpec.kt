package org.vorpal.kosmos.bridge

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.vorpal.kosmos.algebra.morphisms.GroupIsomorphism
import org.vorpal.kosmos.algebra.structures.instances.IntegerAlgebras
import org.vorpal.kosmos.combinatorics.Permutation
import org.vorpal.kosmos.combinatorics.instances.PermutationAlgebras
import org.vorpal.kosmos.core.finiteset.FiniteSet
import org.vorpal.kosmos.laws.lawGraph
import org.vorpal.kosmos.linear.instances.PermMatAlgebras
import org.vorpal.kosmos.linear.instances.PermutationMatrixAlgebras
import org.vorpal.kosmos.linear.ops.DenseMatOps
import org.vorpal.kosmos.linear.values.MatLike
import org.vorpal.kosmos.linear.values.PermMat
import org.vorpal.kosmos.testing.laws.lawTests
import org.vorpal.kosmos.testing.laws.local

/**
 * Pins down the order of composition in the three versions of the symmetric group:
 * `(x ∘ y)(c) = x(y(c))`, which on matrices is the ordinary product `X · Y`.
 *
 * Group laws cannot detect the order, since a group and its opposite both satisfy them. These tests
 * check every pair of elements of `S_3`, the smallest noncommutative symmetric group.
 */
class PermutationGroupCompositionSpec : FunSpec({
    val points = 0 until 3
    val domain = FiniteSet.ordered(points)
    val ring = IntegerAlgebras.IntegerCommutativeRing

    val images = points.flatMap { a -> points.flatMap { b -> points.map { c -> listOf(a, b, c) } } }
        .filter { it.distinct().size == 3 }
    val pairs = images.flatMap { x -> images.map { y -> x to y } }

    fun perm(image: List<Int>): Permutation<Int> = Permutation.of(domain, points.associateWith(image::get))
    fun permMat(image: List<Int>): PermMat = PermMat.of(image.toIntArray())
    fun denseMat(image: List<Int>) = with(PermutationBridge) { permMat(image).toDenseMat(ring) }

    fun Permutation<Int>.image(): List<Int> = points.map(::apply)
    fun PermMat.image(): List<Int> = points.map { this[it] }
    fun <A : Any> MatLike<A>.entries(): List<List<A>> = (0 until rows).map { r -> (0 until cols).map { c -> this[r, c] } }

    /** The expected product: apply y, then x. */
    fun composed(x: List<Int>, y: List<Int>): List<Int> = points.map { c -> x[y[c]] }

    lawTests(lawGraph("composition in permutation groups") {
        local("Permutation: (x ∘ y)(c) = x(y(c))") {
            val group = PermutationAlgebras.symmetricGroup(3)
            pairs.forEach { (x, y) -> group.op(perm(x), perm(y)).image() shouldBe composed(x, y) }
        }

        local("PermMat: (x ∘ y)(c) = x(y(c))") {
            val group = PermMatAlgebras.symmetricGroup(3)
            pairs.forEach { (x, y) -> group.op(permMat(x), permMat(y)).image() shouldBe composed(x, y) }
        }

        local("DenseMat: X ∘ Y is the matrix of x(y(c)), and is the ordinary product X · Y") {
            val group = PermutationMatrixAlgebras.symmetricGroup(ring, 3)
            pairs.forEach { (x, y) ->
                val product = group.op(denseMat(x), denseMat(y)).entries()
                product shouldBe denseMat(composed(x, y)).entries()
                product shouldBe DenseMatOps.matMul(ring, denseMat(x), denseMat(y)).entries()
            }
        }

        local("the isomorphisms between the three groups preserve products in both directions") {
            fun <A : Any, B : Any> check(iso: GroupIsomorphism<A, B>, a: (List<Int>) -> A, b: (List<Int>) -> B,
                                         showA: (A) -> Any, showB: (B) -> Any) {
                pairs.forEach { (x, y) ->
                    showB(iso(iso.domain.op(a(x), a(y)))) shouldBe
                        showB(iso.codomain.op(iso(a(x)), iso(a(y))))
                    showA(iso.backward(iso.codomain.op(b(x), b(y)))) shouldBe
                        showA(iso.domain.op(iso.backward(b(x)), iso.backward(b(y))))
                }
            }

            check(PermutationMatrixIsomorphisms.snPermutationToPermMat(3), ::perm, ::permMat,
                { it.image() }, { it.image() })
            check(PermutationMatrixIsomorphisms.snPermMatToDenseMat(ring, 3), ::permMat, ::denseMat,
                { it.image() }, { it.entries() })
            check(PermutationMatrixIsomorphisms.snPermutationToDenseMat(ring, 3), ::perm, ::denseMat,
                { it.image() }, { it.entries() })
        }
    })
})
