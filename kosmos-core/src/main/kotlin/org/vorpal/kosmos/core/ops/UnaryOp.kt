package org.vorpal.kosmos.core.ops

import org.vorpal.kosmos.core.Symbols

/**
 * A unary operator A -> B with a printable symbol.
 * We want B to be able to be nullable.
 */
interface UnaryOp<A, B> : Op {
    operator fun invoke(a: A): B

    /**
     * Compose on the right: (A -> B) andThen (B -> C) = (A -> C).
     *
     * The symbol follows the usual convention `(g∘f)(a) = g(f(a))`, so `f andThen g` is labelled `g∘f`
     * and `f compose g` is labelled `f∘g`.
     *
     * Member function so callers don't need to import an extension.
     */
    infix fun <C> andThen(other: UnaryOp<B, C>): UnaryOp<A, C> =
        UnaryOp("${other.symbol}${Symbols.COMPOSE}${this.symbol}") { other(this(it)) }

    /**
     * Compose on the left: (A -> B) compose (C -> A) = (C -> B).
     */
    infix fun <C> compose(other: UnaryOp<C, A>): UnaryOp<C, B> =
        other andThen this
}

fun <A, B> UnaryOp(
    symbol: String,
    transform: (A) -> B
): UnaryOp<A, B> = object : UnaryOp<A, B> {
    override val symbol: String = symbol
    override fun invoke(a: A): B = transform(a)
}

fun <A, B> UnaryOp(transform: (A) -> B): UnaryOp<A, B> =
    UnaryOp(Symbols.NOTHING, transform)

/**
 * A closed unary operation A -> A: the unary counterpart of [BinOp].
 *
 * This is an arbitrary function from a type to itself. It is *not* required to preserve any algebraic
 * structure on [A], so it is not necessarily an endomorphism in the algebraic sense: for example,
 * conjugation on the quaternions is an [Endo] that reverses products.
 */
interface Endo<A> : UnaryOp<A, A> {
    /** Compose on the right, staying within [Endo]: `(f andThen g)(a) = g(f(a))`. */
    infix fun andThen(other: Endo<A>): Endo<A> =
        Endo("${other.symbol}${Symbols.COMPOSE}${this.symbol}") { other(this(it)) }

    /** Compose on the left, staying within [Endo]: `(f compose g)(a) = f(g(a))`. */
    infix fun compose(other: Endo<A>): Endo<A> =
        other andThen this
}

fun <A> Endo(
    symbol: String,
    transform: (A) -> A
): Endo<A> = object : Endo<A> {
    override val symbol: String = symbol
    override fun invoke(a: A): A = transform(a)
}

fun <A> Endo(transform: (A) -> A): Endo<A> =
    Endo(Symbols.NOTHING, transform)
