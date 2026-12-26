# Dispersions

A **dispersion** arranges the positive integers in a table, each of them exactly once, by following a single
rule for "what comes next". This package builds these tables and finds where any number sits in them.

**Contents**

1. [How a dispersion is built](#how-a-dispersion-is-built)
2. [Using them](#using-them)
3. [The arrays](#the-arrays)
4. [Adding your own](#adding-your-own)
5. [References](#references)

---

## How a dispersion is built

Take a strictly increasing sequence of positive integers `s(1) < s(2) < s(3) < …` that does not contain 1.
Read it as a rule: `n` is followed by `s(n)`. Then:

- **Column 0** holds the numbers that are *not* in the sequence, in increasing order. Nothing leads to them.
- **Each row** starts there and applies the rule over and over.

```text
D(r, 0)     = the r-th positive integer that is not in s
D(r, c + 1) = s(D(r, c))
```

**Rows are numbered from 1 and columns from 0**, so the column of `x` is the number of times that the rule has
been applied to reach it.

What is true of every dispersion:

- Every positive integer appears exactly once. Undoing the rule from `x` always ends at a number that is not in
  `s`, because `s(1) ≥ 2` forces `s(n) > n`.
- Every row and every column is increasing.
- Any two rows *intersperse*: once the first term of one falls between two consecutive terms of the other, they
  alternate forever.
- There is one row for each number missing from `s`. That is usually infinitely many, but `s(n) = n + 1` misses
  only 1, and gives a single row.

## Using them

| Type | What it is |
|------|------------|
| `IncreasingSequence` | The rule `s`: its terms (`nth`), how many are at most `x` (`count`), membership (`x in s`), and the numbers it misses (`complement`, `complementNth`). |
| `IncreasingSequences` | Ready-made rules. |
| `Dispersion` | The table for a rule: `at`, `position`, `row`, `column`, `antidiagonals`. |
| `Dispersions` | Ready-made tables: `Wythoff`, `Stolarsky`, `Primes`. |

```kotlin
val w = Dispersions.Wythoff

w.row(2.toBigInteger()).take(5).toList()     // [4, 7, 11, 18, 29]
w.column(0).take(5).toList()                 // [1, 4, 6, 9, 12]
w.at(3.toBigInteger(), 2)                    // 16
w.position(16.toBigInteger())                // Position(row=3, column=2)
```

`position` is the inverse of `at`. Rows are infinite, so take only as much of one as you need. `antidiagonals`
visits the whole table in an order that reaches every number eventually.

## The arrays

| Array | Rule: `n` is followed by | In Kosmos | OEIS |
|-------|--------------------------|-----------|------|
| [Powers of two](#powers-of-two) | `2n` | `Dispersion(IncreasingSequences.multiples(BigInteger.TWO))` | |
| [Wythoff array](#the-wythoff-array) | `⌊(n + 1)φ⌋ − 1` | `Dispersions.Wythoff` | A035513 |
| [Stolarsky array](#the-stolarsky-array) | the integer nearest to `nφ` | `Dispersions.Stolarsky` | A035506 |
| [Upper Wythoff](#the-upper-wythoff-dispersion) | `⌊nφ²⌋` | `Dispersion(IncreasingSequences.UpperWythoff)` | |
| [Prime table](#the-prime-table) | the `n`-th prime | `Dispersions.Primes` | A049076 (columns) |
| [Composite table](#the-composite-table) | the `n`-th composite number | `Dispersion(IncreasingSequences.Composites)` | |

Here `φ = (1 + √5)/2 ≈ 1.618` is the golden ratio. Everything involving `φ` is computed exactly, with integer
square roots, so there is no rounding error however large the numbers become.

### Powers of two

```text
r\c │   0   1   2   3   4   5   6
────┼────────────────────────────
  1 │   1   2   4   8  16  32  64
  2 │   3   6  12  24  48  96 192
  3 │   5  10  20  40  80 160 320
  4 │   7  14  28  56 112 224 448
  5 │   9  18  36  72 144 288 576
  6 │  11  22  44  88 176 352 704
```

The simplest example, and a good one for getting the idea. Column 0 has the odd numbers, and every number is an
odd number times a power of two:

```text
D(r, c) = 2ᶜ · (2r − 1)
```

In binary, each step to the right appends a zero, so the column of `x` is the number of zeros at the end of `x`.

### The Wythoff array

```text
r\c │   0   1   2   3   4   5   6
────┼────────────────────────────
  1 │   1   2   3   5   8  13  21
  2 │   4   7  11  18  29  47  76
  3 │   6  10  16  26  42  68 110
  4 │   9  15  24  39  63 102 165
  5 │  12  20  32  52  84 136 220
  6 │  14  23  37  60  97 157 254
```

**Every row is a Fibonacci-type sequence**: each term is the sum of the previous two. Row 1 consists of Fibonacci
numbers, and row 2 of Lucas numbers. Every sequence of positive integers that follows the Fibonacci rule
eventually agrees with one of the rows.

It does for Fibonacci numbers what the previous table does for powers of two. By Zeckendorf's theorem, every
positive integer is a sum of distinct, nonconsecutive Fibonacci numbers in exactly one way. The rule replaces each
of them by the next Fibonacci number:

```text
 4 = 3 + 1
 7 = 5 + 2
11 = 8 + 3
```

So the column of `x` tells which Fibonacci number is the smallest one in `x`: column `c` means `F(c + 2)`, where
`F(1) = F(2) = 1`. For example, `16 = 13 + 3`, and `3 = F(4)`, so 16 is in column 2.

### The Stolarsky array

```text
r\c │   0   1   2   3   4   5   6
────┼────────────────────────────
  1 │   1   2   3   5   8  13  21
  2 │   4   6  10  16  26  42  68
  3 │   7  11  18  29  47  76 123
  4 │   9  15  24  39  63 102 165
  5 │  12  19  31  50  81 131 212
  6 │  14  23  37  60  97 157 254
```

Consecutive terms of a Fibonacci-type sequence have a ratio close to `φ`, so "multiply by `φ` and round to the
nearest integer" is a natural rule. Again, **every row is a Fibonacci-type sequence**.

It differs from the Wythoff array only in how it rounds. The Wythoff rule rounds `nφ` up more readily, as soon as
its fractional part is more than about 0.382, rather than 0.5. The first difference is at `n = 4`, where
`4φ ≈ 6.47`: the Stolarsky rule gives 6, and the Wythoff rule gives 7. The Lucas numbers 4, 7, 11, … are
therefore a row of the Wythoff array, while here 7 starts a new row.

### The upper Wythoff dispersion

```text
r\c │    0    1    2    3    4    5    6
────┼───────────────────────────────────
  1 │    1    2    5   13   34   89  233
  2 │    3    7   18   47  123  322  843
  3 │    4   10   26   68  178  466 1220
  4 │    6   15   39  102  267  699 1830
  5 │    8   20   52  136  356  932 2440
  6 │    9   23   60  157  411 1076 2817
```

**Despite the name, this is not the Wythoff array.** Since `φ²` is two steps of `φ`, each row takes every *second*
term of a Fibonacci-type sequence. Row 1 is the Fibonacci sequence without the terms in brackets:

```text
1, (1), 2, (3), 5, (8), 13, (21), 34, …
```

The rows therefore follow a different rule, in which each term is three times the previous one, minus the one
before that: `13 = 3 · 5 − 2`.

The sequence `⌊nφ²⌋` = 2, 5, 7, 10, 13, … comes from *Wythoff's game*. Two players take turns removing counters
from two piles: either any number from one pile, or the same number from both. Whoever takes the last counter wins.
The positions that lose for the player about to move pair the `n`-th number missing from the sequence with the
`n`-th number in it: (1, 2), (3, 5), (4, 7), (6, 10), … The two numbers in the `n`-th pair differ by `n`.

### The prime table

```text
r\c │    0    1    2    3    4
────┼─────────────────────────
  1 │    1    2    3    5   11
  2 │    4    7   17   59  277
  3 │    6   13   41  179 1063
  4 │    8   19   67  331 2221
  5 │    9   23   83  431 3001
```

Here 4 is followed by 7, the 4th prime, and 7 is followed by 17, the 7th prime.

Column 0 has the numbers that are not prime. In general, the column of `x` is its **order of primeness**: how many
times you can ask "which prime is this?" before reaching a number that is not prime. From 31, the answers are
11, 5, 3, 2 and 1, so 31 has order 5. The numbers in column 2 or later are the primes whose position among the
primes is itself prime: 3, 5, 11, 17, 31, 41, …

Unlike in the arrays above, the terms of a row have no known simple formula, and they grow faster and faster: the
ratio between neighbours is roughly the logarithm of the smaller one, rather than a constant.

**This table is only practical for small values.** The primes are found by trial division.

### The composite table

```text
r\c │   0   1   2   3   4   5   6
────┼────────────────────────────
  1 │   1   4   9  16  26  39  56
  2 │   2   6  12  21  33  49  69
  3 │   3   8  15  25  38  55  77
  4 │   5  10  18  28  42  60  84
  5 │   7  14  24  36  52  74 100
  6 │  11  20  32  48  68  93 124
```

The mirror image of the prime table: 1 is followed by 4, the first composite number, and 4 by 9, the fourth.
Column 0 has 1 and the primes. It has the same practical limits as the prime table.

## Adding your own

Implement `nth` and `count`. The sequence must be strictly increasing, and it must not contain 1:

```kotlin
/** 4, 9, 16, 25, … */
object SquaresFromFour : IncreasingSequence {
    override fun nth(n: BigInteger): BigInteger {
        require(n.signum() > 0)
        return (n + BigInteger.ONE).pow(2)
    }

    override fun count(x: BigInteger): BigInteger =
        if (x.signum() <= 0) BigInteger.ZERO else x.sqrt() - BigInteger.ONE
}

val squares = Dispersion(SquaresFromFour)
```

If the sequence misses only **finitely many** positive integers, also override `complementSize` to say how many.
Otherwise, looking for a row that does not exist would never end.

To test a new sequence, use `IncreasingSequenceLaws` and `DispersionLaws` from `kosmos-laws`.

## References

- C. Kimberling, "Interspersions and dispersions", *Proceedings of the American Mathematical Society* 117 (1993),
  313–321.
- K. B. Stolarsky, "A set of generalized Fibonacci sequences such that each natural number belongs to exactly
  one", *Fibonacci Quarterly* 15 (1977), 224.
- D. R. Morrison, "A Stolarsky array of Wythoff pairs", in *A Collection of Manuscripts Related to the Fibonacci
  Sequence*, Fibonacci Association (1980), 134–136.
- OEIS: [A035513](https://oeis.org/A035513) (Wythoff array), [A035506](https://oeis.org/A035506) (Stolarsky
  array), [A001950](https://oeis.org/A001950) (upper Wythoff sequence), [A049076](https://oeis.org/A049076)
  (orders of primeness).
