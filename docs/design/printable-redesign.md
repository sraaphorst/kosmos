# Printable redesign: a structured math-presentation library

Status: **draft for review** (2026-11-24). Tracking issue: #91. No code yet. The demos in §8 are the acceptance tests for the first milestone.

---

## 0. TL;DR

1. **Three layers.** A value `A` becomes a **`MathExpr`** (a presentation tree: structure only, no algebra), which becomes a **`Doc`** (Wadler-style layout plus a separate **grid** facility), which becomes a `String` through one of three **backends**: Unicode, ASCII, LaTeX.
2. **`Printable<A>` stays the boundary.** Everything that takes `pr: Printable<A>` today keeps working. A `Printable<A>` built the new way is just "present, then render". `Printable.default()` stays one shared instance.
3. **Structure goes all the way down.** Nested printers compose through `Presenter<A>` (`A → MathExpr`), so a polynomial knows its complex coefficient is a sum and parenthesizes it. Old string printers plug in as an **opaque** node with conservative parentheses.
4. **Parentheses come from rules, never from guesswork:** precedence, fixity, and a minimum binding strength per operand position. The engine **never flattens or reorders**. `a(bc)` and `(ab)c` stay different, because Kosmos has octonions.
5. **Settings are independent and enter at one stage each:** numeric style and truncation at presentation, backend at `MathExpr → Doc`, layout and text width at `Doc → String`.
6. **Milestone 1 is small:** the engine, presenters for ℤ, ℚ, ℝ, `Poly` and `DenseMat`, and golden tests for the four demos. Families migrate one PR at a time afterwards. Parsing is out of scope.

---

## 1. Goals and non-goals

### Goals

- One description of a value gives correct Unicode, ASCII and LaTeX output.
- Correct parentheses for arbitrarily nested structures (coefficients inside polynomials inside matrices).
- Faithful grouping for nonassociative and noncommutative structures.
- Aligned matrices that actually align (Unicode-aware widths).
- Honest naming of numeric display choices ("rounded to 12 significant digits", "snap near-zero to 0") instead of "strict" and "pretty".
- No change to the law framework's API or identity-based dedupe.

### Non-goals (this redesign)

- **Symbolic computation.** `MathExpr` never simplifies, cancels, expands, sorts, or evaluates. If a presenter wants a normal form, it builds it from the *value* before presenting.
- **Parsing** and `parse(render(x)) == x`. See §11.
- **True 2D typesetting** in the terminal (stacked fractions, tall cells, baselines). See §11.
- MathML, HTML, ANSI colour.

---

## 2. What exists today

| Piece | Where | What it does | Problem |
|---|---|---|---|
| `Printable<in A>` | `core/render/Printable.kt` | `fun interface`, `A → String`, `contramap`, `pairPrintable` | Fine as a boundary. Output is an opaque string, so callers can't tell whether to parenthesize it. |
| `Printable.default()` | same | `toString()` | On K61 (#285) it already returns one shared `DEFAULT`; law dedupe keys on it. **Must stay.** |
| `LinearCombinationPrintable` | `core/render/LinearCombinationPrintable.kt` | Signs via `SignedOps`, drops zero terms, omits coefficient 1 | Coefficients arrive as finished strings: `magStr + basis`. A rational `3/4` gives `3/4e₁`, which reads as `3/(4e₁)`. A complex coefficient `1 + 2i` would give `1 + 2ix`. |
| `liftPrintablePretty` | `linear/instances/DenseMatAlgebras.kt:625` | Renders cells, pads with `padStart(length)` | `String.length` counts UTF-16 units: `𝕆` is 2, `ℤ` is 1, so columns drift. Layout and truncation are fused with cell printing. No LaTeX. |
| Real "strict" and "pretty" | `RealAlgebras.kt:94–125` | strict = exact zero test; default = snap to 0 if ≈ 0; pretty = `%.12g` and trim | Three variants that mix two independent choices (zero-snapping, digit count) under vague names. |
| `Rational.toString()` | `core/rational/Rational.kt:56` | `n/d` | Fine as text, but has no precedence, so it can't be safely embedded. |
| `Poly<A>` | `algebra/poly/Poly.kt` | none | No printer at all. |
| `Symbols` | `core/Symbols.kt` | 131 `const val` strings | One spelling per symbol. No ASCII or LaTeX form. Mixes identities (ℤ), operators (⊗), and fragments (`⁻¹`, `\|·\|²`). |
| `Op.symbol: String` | `core/ops/Op.kt` | Operator glyph | No precedence or fixity. Laws build expressions by string concatenation. |
| Law messages | e.g. `laws/property/AssociativityLaw.kt:27,58,64` | `"$left ${op.symbol} $right"` | Leaves are unparenthesized. See the bug below. |

### The motivating bug (real, today)

`AssociativityLaw` with octonions, `a = 1 + e₁`, `b = e₂`, `c = e₄` (shown with `·` as the operator symbol). Today's message:

```text
Associativity failed:
1 + e₁ · (e₂ · e₄) = 1 + e₁ · e₆ = e₆ - e₇
(1 + e₁ · e₂) · e₄ = e₂ + e₃ · e₄ = e₆ + e₇
```

Every left-hand side is wrong as written: `1 + e₁ · e₆` reads as `1 + (e₁e₆)`. With the redesign (Milestone 3) the same failure prints:

```text
Associativity failed:
(1 + e₁) · (e₂ · e₄) = (1 + e₁) · e₆ = e₆ − e₇
((1 + e₁) · e₂) · e₄ = (e₂ + e₃) · e₄ = e₆ + e₇
```

(Values computed with Kosmos's Cayley–Dickson product `(a, b)(c, d) = (ac − d*b, da + bc*)`; see §8.4.)

### Relation to issue #91

#91 ("Printing Redesign: Notation + Renderer") sketched the notation core this design keeps: fixity (prefix, infix, postfix, function, mixfix), precedence plus associativity plus operand position for parentheses, a small expression tree, several house styles, and a home in its own package. This design adds what that sketch left open: the `Doc` layout layer and grids, structured coefficient printers (`A → MathExpr`) with an opaque migration node, LaTeX, numeric style and truncation as separate settings, a text width policy, and explicit non-associative grouping.

One deliberate change: #91 looked notation up **globally by the operator's symbol string** (`PrintStyle.notationFor(opSymbol, arity)`). Here notation is a **local value** (`InfixOp`, `MixfixOp`) attached where the tree is built, because one glyph can mean several operations and custom operations shouldn't need registration. House styles become backends (Unicode, ASCII, LaTeX); #91's Kotlin-like style is deferred (§11).

### Related issues

- #166 (clean up ops and op product constructions) reworks `BinOp`, `Endo` and the op typealiases. Keep it consistent with §4: symbol identity is separate from operator notation, and `Op.symbol` stays a `String` until M4.
- Future users: #163 (Lamplighter, an optional Laurent-polynomial printer, a good `polynomial` presenter demo with negative exponents), #156 (KleinianInt) and #250 (sedenions) just need presenters.

---

## 3. Architecture

```text
            Presenter<A>                 backend rules              Doc renderer
   A  ──────────────────▶  MathExpr  ───────────────────▶  Doc  ───────────────────▶  String
        numeric style,                  Unicode / ASCII /         width, inline/block,
        truncation,                     LaTeX spelling,           grid alignment,
        sign extraction                 parenthesization          TextWidth policy
```

- **`Presenter<in A>`**: `A → MathExpr`. Knows about the *value*: its zero, one, sign (`SignedOps`), basis, and how to approximate it. This is the only stage that looks at values.
- **`MathExpr`**: an immutable tree that says *what* is written, not how. No backend-specific text.
- **Backend** (`MathExpr → Doc`): chooses spellings (`ℤ` / `Z` / `\mathbb{Z}`) and inserts parentheses. Parenthesization lives here because it is backend-dependent: an inline `3/4` needs parentheses before `x`, but LaTeX `\frac{3}{4}` doesn't.
- **`Doc`** (`Doc → String`): line breaking, indentation, grids, width measurement.
- **`Printable<A>`**: unchanged interface. `presenter.printable(config)` gives one.

### Where each setting enters

| Setting | Stage | Examples | Lossy? |
|---|---|---|---|
| Numeric style | Presenter | shortest round-trip, 12 significant digits, snap near-zero to 0 | **Yes**: changes the value shown |
| Truncation | Presenter | matrix `maxRows`/`maxCols`, polynomial `maxTerms` | **Yes**: produces `Elided` nodes |
| Notation choices | Presenter | implicit vs explicit product, slash vs stacked fraction, term order | No |
| Backend | `MathExpr → Doc` | Unicode, ASCII, LaTeX | No |
| Layout | `Doc → String` | page width, inline vs block grids, alignment | No |
| Text width policy | `Doc → String` | code points, combining marks, wide characters | No |

Each setting has exactly one home, so they combine freely: exact rationals in an aligned Unicode matrix, rounded reals in an ASCII matrix, exact rationals in LaTeX. Lossy settings live in the presenter so that a lossy `Printable` has an honest name (`printableReal12Digits`), and the renderer is always faithful to the tree it is given.

---

## 4. `MathExpr`: the node model

A sketch, not final API:

```kotlin
sealed interface MathExpr {
    // ── leaves ──
    data class Num(val digits: String, val exp10: Int? = null) : MathExpr   // non-negative magnitude; sign is structural
    data class Sym(val symbol: Symbol) : MathExpr                           // x, i, e, ℤ, π
    data class Opaque(val text: String, val binding: Binding = Binding.Loose) : MathExpr
    data class Elided(val dir: Ellipsis) : MathExpr                          // ⋯ ⋮ ⋱ from truncation

    // ── operators ──
    data class Neg(val x: MathExpr) : MathExpr                               // −x
    data class Infix(val op: InfixOp, val left: MathExpr, val right: MathExpr) : MathExpr
    data class Prefix(val op: PrefixOp, val x: MathExpr) : MathExpr         // ¬p, ∂f
    data class Postfix(val op: PostfixOp, val x: MathExpr) : MathExpr       // x⁻¹, x*, n!
    data class Chain(val op: InfixOp, val operands: List<MathExpr>) : MathExpr  // explicit n-ary, see R8

    // ── linear combinations ──
    data class Sum(val terms: List<Term>) : MathExpr                         // t₁ ± t₂ ± …
    data class Term(val sign: Sign, val body: MathExpr)

    // ── positional ──
    data class Frac(val num: MathExpr, val den: MathExpr) : MathExpr
    data class Sup(val base: MathExpr, val exp: MathExpr) : MathExpr       // x², x⁻¹
    data class Sub(val base: MathExpr, val index: MathExpr) : MathExpr     // e₁, x_{n+1}

    // ── delimited ──
    data class Apply(val fn: MathExpr, val args: List<MathExpr>) : MathExpr   // f(x, y), N(o)
    data class Mixfix(val notation: MixfixOp, val items: List<MathExpr>) : MathExpr  // |x|, ⌊x⌋, ⟨x, y⟩
    data class Tuple(val items: List<MathExpr>, val delims: Delims = Delims.Parens) : MathExpr
    data class Grid(val rows: List<List<MathExpr>>, val delims: Delims = Delims.Brackets,
                    val caption: MathExpr? = null) : MathExpr
    data class Group(val x: MathExpr) : MathExpr                             // forced parentheses
}
```

Notes:

- **Signs are structural.** `Num` is always a magnitude; a negative number is `Neg(Num(...))`. The presenter decides negativity using `SignedOps`, never by looking at a string.
- **`Sum` vs `Infix(+)`.** A `Sum` is what a linear-combination presenter builds deliberately: an ordered list of signed terms. `Infix(PLUS, a, Infix(MINUS, b, c))` is a binary tree and keeps its grouping: `a + (b − c)`. The engine never converts one into the other.
- **Two products.** `Mul` (the algebra's product, non-associative notation) and `Scale` (scalar or coefficient times basis element, left-associative notation). Both are usually spelled by juxtaposition. They differ only in their parenthesization rules (§5).
- **`Mixfix`** (from #91) covers every bracket-like notation without special cases: a `MixfixOp` holds an open token, a separator and a close token per backend, e.g. `|x|` / `|x|` / `\lvert x \rvert`, `⌊x⌋` / `floor(x)` / `\lfloor x \rfloor`, `⟨x, y⟩` / `<x, y>` / `\langle x, y \rangle`. Its items are a delimited context (R4).
- **`Opaque`** wraps legacy strings. `Binding.Loose` (default) means "could be anything", so it gets parentheses in any operand position. `Binding.Atomic` is a promise from the caller that the text is a single token (a label like `e₁`).

### Symbols: identity vs spelling

```kotlin
class Symbol(val id: String, val unicode: String, val ascii: String, val latex: String)

object MathSymbols {
    val Z  = Symbol("Z",  "ℤ", "Z",  "\\mathbb{Z}")
    val O  = Symbol("O",  "𝕆", "O",  "\\mathbb{O}")
    val PI = Symbol("pi", "π", "pi", "\\pi")
    fun letter(c: Char) = Symbol(c.toString(), c.toString(), c.toString(), c.toString())
}
```

- **Identity** is `id`. Two symbols with the same `id` are the same symbol, whatever their spellings.
- **Operator notation is separate from the symbol** and is local, not registered globally:

```kotlin
class InfixOp(
    val symbol: Symbol?,          // null = juxtaposition
    val prec: Int,
    val leftMin: Int,             // minimum binding strength required of the left operand
    val rightMin: Int,            // … and of the right operand
    val spacing: Spacing = Spacing.Spaced,
)

val boxTimes = InfixOp.nonAssoc(MathSymbols.BOX_TIMES, Prec.PRODUCT)   // defined where it is used
```

Associativity is sugar over `leftMin` and `rightMin`: left-associative means `leftMin = prec, rightMin = prec + 1`, non-associative means both are `prec + 1`. Per-position minimums also cover the odd cases, like `/` whose right operand must bind tighter than juxtaposition.

- **Migration:** `Symbols` (the string constants) and `Op.symbol: String` stay as they are. `InfixOp.fromLegacy(op.symbol)` builds a non-associative product-precedence operator with an opaque spelling, which is exactly what `AssociativityLaw` assumes today. New `MathSymbols` entries are added only as presenters need them; no big-bang rename.

---

## 5. Parenthesization rules

Every node gets a **binding strength** per backend. When a child sits in an operand position with minimum `m`, it is wrapped in parentheses iff `strength(child) < m`.

| Node | Strength (Unicode, ASCII) | Strength (LaTeX) | Operand minimums |
|---|---|---|---|
| `Opaque(Loose)` | 0 | 0 | — |
| `Sum`, `Infix(+/−)` | 10 | 10 | left 10, right 11; later `Sum` terms 11 |
| explicit product `·`, `×`, `⊗`, `∘` (default non-assoc) | 20 | 20 | 21 / 21 |
| inline `Frac` (`a/b`), `Infix(/)` | 20 | — | left 20, right 31 |
| `Neg` | 25 | 25 | operand 30 |
| `Mul` (juxtaposition, non-assoc) | 30 | 30 | 31 / 31 |
| `Scale` (juxtaposition, left-assoc) | 30 | 30 | left 30, right 31 |
| `Sup` | 50 | 50 | base 51; exponent: see R5 |
| `Sub` | 60 | 60 | base 61 |
| atoms, `Apply`, `Mixfix`, `Tuple`, `Group`, `Grid`, LaTeX `Frac` | 100 | 100 | items reset to 0 (R4) |

Rules on top of the table:

- **R1, sign clash.** A `Neg` directly to the right of a binary `+`/`−`, or as the body of a non-first `Sum` term, is parenthesized: `a − (−b)`, never `a − −b`.
- **R2, never flatten.** `Infix(op, Infix(op, a, b), c)` is never printed as `Chain(op, [a, b, c])`, and double negation is never cancelled. The engine only prints what it is given.
- **R3, never reorder.** Operand order is preserved everywhere.
- **R4, delimited contexts reset.** Mixfix items, tuple items, grid cells, function arguments, and LaTeX braces (`{…}`) have minimum 0, so their contents never get extra parentheses.
- **R5, exponents.** Unicode uses superscript characters if every character of the exponent has one (`²`, `⁻¹`, `ⁿ⁺¹`); otherwise it falls back to `^(…)`. ASCII always uses `^`, adding parentheses unless the exponent is an atom. LaTeX uses `^{…}`, so any exponent is fine. Subscripts follow the same pattern: `e₁` in Unicode, `e1` in ASCII (Open question 4), `e_{1}` in LaTeX.
- **R6, digit glue.** If juxtaposition would put a digit right after a digit (`Mul(2, 3)`), an explicit product sign is inserted: `2·3`, `2*3`, `2 \cdot 3`.
- **R7, ASCII juxtaposition.** ASCII spells juxtaposition as `*`, except for a numeric literal followed by a single-letter symbol (`2i`, `3x`). This keeps `e1*e2` from reading as `e1e2`.
- **R8, explicit chains.** A presenter that *knows* an operation is associative may build `Chain(op, [a, b, c])`, printed `a + b + c` or `abc`. Only presenters do this, never the engine.
- **R9, LaTeX sizing.** Parentheses in LaTeX use `\left( … \right)` when the content contains a `Frac` or `Grid`; plain `( … )` otherwise.
- **R10, structural sign hoisting.** A linear-combination presenter whose coefficient *presents as* `Neg(e)` may print the term as `− e·basis`. This reads structure, not strings, and it is valid in any ring with a bilinear product. A coefficient that presents as a `Sum` beginning with a negative term is *not* hoisted, since that would need algebra: `+ (−1 − 2i)x`.

---

## 6. Composition

```kotlin
fun interface Presenter<in A> {
    fun present(a: A): MathExpr

    companion object {
        private val DEFAULT: Presenter<Any?> = Presenter { MathExpr.Opaque(it.toString()) }
        fun <A> default(): Presenter<A> = DEFAULT          // one shared instance, like Printable.default()
    }
}

fun <A, B> Presenter<B>.contramap(f: (A) -> B): Presenter<A>
fun <A> Presenter<A>.printable(config: RenderConfig = RenderConfig.Unicode): Printable<A>

/** Migration path: an existing string printer as an opaque leaf. */
fun <A> Printable<A>.opaque(binding: Binding = Binding.Loose): Presenter<A>
```

Combinators are the first version of the DSL, as plain functions:

```kotlin
Presenters.integer                                       // ℤ
Presenters.rational(style = RationalStyle.Slash)         // ℚ: 3/4 inline, \frac in LaTeX
Presenters.real(digits = Digits.Shortest, zeroSnap = null)

linearCombination(basis: List<MathExpr>, decompose, coeff: Presenter<C>, signed: SignedOps<C>?, eq, zero, one)
polynomial(variable: Symbol, coeff: Presenter<C>, eq, zero, one, signed: SignedOps<C>? = null,
           order = TermOrder.Descending, maxTerms: Int? = null)
matrix(cell: Presenter<A>, delims = Delims.Brackets, truncation = Truncation(6, 6),
       caption = Caption.WhenTruncated)
```

A Kotlin builder syntax (`math { (frac(3, 4) * x) - q }`) is **deferred** until Milestone 1 shows which constructions people actually write by hand. It sits on top of these constructors, so it adds nothing new.

### Identity rules (law dedupe)

- `Printable.default()` and `Presenter.default()` each return one shared instance.
- Named printables stay `val`s (`printableReal`, `printableOctonion`, …), so each is built once. **Never** turn one into a `get()` or a `fun` that rebuilds it: that breaks dedupe silently.
- `opaque()` and `printable(config)` build new instances; store the result in a `val`.

### Mapping today's Real variants

| Today | New presenter | Meaning |
|---|---|---|
| `printableRealStrict` | `real(Digits.Shortest, zeroSnap = null)` | exact `Double` round-trip |
| `printableReal` | `real(Digits.Shortest, zeroSnap = eqRealApprox)` | snap values ≈ 0 to `0` |
| `printableRealPretty` | `real(Digits.Significant(12), zeroSnap = eqRealApprox)` | 12 significant digits, trimmed |

The `val` names can stay for now; the new KDoc says exactly what each one does.

---

## 7. `Doc`, grids and text width

### Doc core (Wadler / Leijen)

`Text(s)`, `Line` (a space when flat, a newline when broken), `SoftLine`, `Concat`, `Nest(indent, d)`, `Group(d)` (lay out flat if it fits). Reference: Wadler, *A prettier printer*. Long sums and polynomials break at `±` and indent when they exceed the width.

### Grid (separate facility)

The Wadler combinators don't measure columns, so `Grid` is its own `Doc` primitive:

- `Grid(rows: List<List<Doc>>, align: List<Align>, colSep: String)`.
- The renderer lays out each cell **flat**, measures it with the `TextWidth` policy, and pads to the column width.
- **v1 restriction:** cells are single-line. A grid nested inside another expression (a matrix as a coefficient, a matrix of matrices) renders **inline**. Only a top-level grid renders as a block.
- LaTeX doesn't use the Doc grid at all. It renders `Grid` structurally as `\begin{bmatrix} … & … \\ … \end{bmatrix}` (`pmatrix` for `Delims.Parens`). It never pads and never measures `\mathbb{Z}`.

### Text width policy

```kotlin
fun interface TextWidth { fun width(s: String): Int }
```

Default `TextWidth.Terminal`: counts code points, gives combining marks (`Mn`, `Me`) width 0, and gives East Asian Wide/Fullwidth width 2. Documented as a heuristic (fonts and terminals differ; see UAX #11). It's replaceable per `RenderConfig`.

Today's bug, from `padStart(length)` with `𝕆` (2 UTF-16 units) and `ℤ` (1):

```text
today                 with TextWidth.Terminal
   [𝕆,  1]            ⎡ 𝕆   1 ⎤
   [ ℤ, 10]           ⎣ ℤ  10 ⎦
```

---

## 8. The four demos (golden outputs)

These strings become Milestone 1's golden tests. All use the default Unicode minus `−` (U+2212); see Open question 1.

### 8.1 A rational inside an expression

**Tree 1a**, a binary minus whose right operand is a negative rational (built by hand):
`Infix(MINUS, Scale(q(3/4), x), q(−2/5))`

| Backend | Output |
|---|---|
| Unicode | `(3/4)x − (−2/5)` |
| ASCII | `(3/4)*x - (-2/5)` |
| LaTeX | `\frac{3}{4}x - \left(-\frac{2}{5}\right)` |

The tree is printed faithfully (R1, R2). Nothing simplifies `− (−2/5)`.

**Tree 1b**, the same numbers as a linear combination over ℚ with basis `(x, 1)`, built by `linearCombination(..., signed = SignedRational)`:

| Backend | Output |
|---|---|
| Unicode | `(3/4)x − 2/5` |
| ASCII | `(3/4)*x - 2/5` |
| LaTeX | `\frac{3}{4}x - \frac{2}{5}` |

The sign moves into the sum because the *presenter* asked `SignedRational` (value level), not because the renderer saw a `-`.

**Tree 1c**, a power of a negative rational: `Sup(q(−1/2), 2)`

| Backend | Output |
|---|---|
| Unicode | `(−1/2)²` |
| ASCII | `(-1/2)^2` |
| LaTeX | `\left(-\frac{1}{2}\right)^{2}` |

Why `(3/4)x` and not `3/4x`: inline `/` has strength 20 and `Scale` requires 30 on the left. In LaTeX, `\frac` has strength 100, so it needs no parentheses. An integral rational presents as `Num`: `3x`.

### 8.2 Polynomials with structured coefficients

**2a**, `p ∈ ℤ[i][x]`, coefficients from `x²` down: `1 + 2i`, `−i`, `3 − i`.

| Backend | Output |
|---|---|
| Unicode | `(1 + 2i)x² − ix + (3 − i)` |
| ASCII | `(1 + 2i)*x^2 - i*x + (3 - i)` |
| LaTeX | `(1 + 2i)x^{2} - ix + (3 - i)` |

- `1 + 2i` presents as a `Sum` (strength 10 < 30), so it gets parentheses.
- `−i` presents as `Neg(Sym(i))`, a single negative term, so the polynomial hoists it (R10): `− ix`.
- `3 − i` keeps its parentheses as a later term (R2). Splicing it into `+ 3 − i` would be flattening, which is a presenter option for later, not an engine behavior.

**2b**, `q ∈ (ℤ[y])[x]`, coefficients from `x³` down: `1`, `y + 1`, `−2y`, `y² − 1`.

| Backend | Output |
|---|---|
| Unicode | `x³ + (y + 1)x² − 2yx + (y² − 1)` |
| ASCII | `x^3 + (y + 1)*x^2 - 2y*x + (y^2 - 1)` |
| LaTeX | `x^{3} + (y + 1)x^{2} - 2yx + (y^{2} - 1)` |

- Coefficient `1` is omitted by an `eq(c, one)` check on the **value**, as today.
- `−2y` presents as `Neg(Scale(2, y))` and is hoisted. `Scale` is left-associative, so `Scale(Scale(2, y), x)` prints `2yx` without parentheses.

### 8.3 A matrix of those expressions

`M ∈ Mat₂(ℚ[x])`:

```text
row 0:  (3/4)x − 2/5     x²
row 1:  −1               (1/2)x + 1
```

**Inline** (`Layout.Inline`, or any grid nested inside an expression):

| Backend | Output |
|---|---|
| Unicode | `[[(3/4)x − 2/5, x²], [−1, (1/2)x + 1]]` |
| ASCII | `[[(3/4)*x - 2/5, x^2], [-1, (1/2)*x + 1]]` |

**Aligned block** (`Layout.Block`, top level, right-aligned columns, as today):

Unicode:
```text
⎡ (3/4)x − 2/5          x² ⎤
⎣           −1  (1/2)x + 1 ⎦
```

ASCII:
```text
[ (3/4)*x - 2/5          x^2 ]
[            -1  (1/2)*x + 1 ]
```

**LaTeX** (always structural, layout ignored):
```latex
\begin{bmatrix}
\frac{3}{4}x - \frac{2}{5} & x^{2} \\
-1 & \frac{1}{2}x + 1
\end{bmatrix}
```

Cells reset to minimum 0 (R4), so `(3/4)x − 2/5` gets no outer parentheses. A one-row Unicode matrix uses plain `[ … ]`.

**3b, truncation**: a 3×4 integer matrix `[[1,2,3,4],[5,6,7,8],[9,10,11,12]]` with `Truncation(maxRows = 2, maxCols = 2)`. The caption appears only when something was cut (`Caption.WhenTruncated`):

Unicode:
```text
3×4 matrix:
⎡ 1  2  ⋯ ⎤
⎢ 5  6  ⋯ ⎥
⎣ ⋮  ⋮  ⋱ ⎦
```

ASCII:
```text
3x4 matrix:
[ 1  2  ... ]
[ 5  6  ... ]
[ :  :  ... ]
```

LaTeX (no caption):
```latex
\begin{bmatrix}
1 & 2 & \cdots \\
5 & 6 & \cdots \\
\vdots & \vdots & \ddots
\end{bmatrix}
```

### 8.4 Grouping is preserved: `a(bc)` vs `(ab)c`

**Presentation only.** Two hand-built trees with `Mul` (juxtaposition, non-associative):

| Tree | Unicode | ASCII | LaTeX |
|---|---|---|---|
| `Mul(a, Mul(b, c))` | `a(bc)` | `a*(b*c)` | `a(bc)` |
| `Mul(Mul(a, b), c)` | `(ab)c` | `(a*b)*c` | `(ab)c` |
| same with explicit `·` | `a · (b · c)` / `(a · b) · c` | `a * (b * c)` / `(a * b) * c` | `a \cdot (b \cdot c)` / `(a \cdot b) \cdot c` |
| leaves `e₁, e₂, e₄` | `e₁(e₂e₄)` / `(e₁e₂)e₄` | `e1*(e2*e4)` / `(e1*e2)*e4` | `e_{1}(e_{2}e_{4})` / `(e_{1}e_{2})e_{4}` |

Both sides get parentheses because `Mul` is declared non-associative (minimums 31/31). Nothing about octonions is involved yet: this is pure presentation.

**Evaluation, separately.** Evaluate both trees in `𝕆` (Kosmos's `RealOctonion`) with `a = e₁, b = e₂, c = e₄`, then format the resulting *values* with `printableOctonion`:

| Expression | Value | Printed value |
|---|---|---|
| `e₁(e₂e₄)` | `e₁e₆` | `−e₇` |
| `(e₁e₂)e₄` | `e₃e₄` | `e₇` |

The values differ because `(e₁, e₂, e₄)` don't lie in a common quaternion subalgebra. These were computed with a standalone re-implementation of Kosmos's product `(a, b)(c, d) = (ac − d*b, da + bc*)` (σ = 1, indexing `e₁e₂ = e₃`, `e₂e₄ = e₆`, `e₁e₆ = −e₇`, `e₃e₄ = e₇`). Milestone 1's test pins them against the real `OctonionDivisionAlgebra`.

**The separation:** the tree knows nothing about octonions, and the value printer knows nothing about how the value was produced. A value can't recover its history, so printing `−e₇` never shows `e₁(e₂e₄)`. A law message (§2) uses both: a tree whose leaves are presented values.

---

## 9. Backends at a glance

| Thing | Unicode | ASCII | LaTeX |
|---|---|---|---|
| minus | `−` (U+2212) | `-` | `-` |
| juxtaposition | `ab` | `a*b` (R7) | `ab` |
| explicit product | `·` | `*` | `\cdot` |
| power | `x²`, `x^(n+1)` fallback | `x^2`, `x^(n+1)` | `x^{2}` |
| subscript | `e₁` | `e1` | `e_{1}` |
| fraction | `3/4` (strength 20) | `3/4` | `\frac{3}{4}` (strength 100) |
| ℤ | `ℤ` | `Z` | `\mathbb{Z}` |
| ellipses | `⋯ ⋮ ⋱` | `... : ...` | `\cdots \vdots \ddots` |
| scientific | `1.5×10⁻⁷` | `1.5e-7` | `1.5 \times 10^{-7}` |
| `Opaque` text | as is | as is | `\text{…}` with escaping |

`RenderConfig(backend, layout = Layout.Auto(width = 100), textWidth = TextWidth.Terminal)`, with presets `RenderConfig.Unicode` (the default, matching today), `.Ascii` and `.Latex`.

---

## 10. Milestone 1 (small, first PR)

**Adds (new package `core.render.math`, nothing existing changes behavior):**

1. `MathExpr`, `Symbol`, `MathSymbols` (only the symbols the demos need), `InfixOp`/`PrefixOp`/`PostfixOp`, `Presenter`.
2. The parenthesizer and the three backends (§5, §9).
3. `Doc` core + `Grid` + `TextWidth.Terminal`.
4. Presenters: `integer`, `rational`, `real` (three `Digits`/`zeroSnap` combinations), `linearCombination`, `polynomial` (Kosmos's first `Poly` printer), `matrix` for `DenseMat`.
5. `Printable<A>.opaque()` and `Presenter<A>.printable(config)`.

**Tests:**

- The demos of §8 as golden tests, all three backends (about 40 strings).
- The `𝕆`/`ℤ` alignment case from §7.
- Octonion values in §8.4 against `OctonionDivisionAlgebra`.
- Identity: `Presenter.default() === Presenter.default()`, and `Printable.default()` unchanged.
- Property test: no output contains `+ −`, `− −`, or `−−`. Optional stretch: a test-only precedence-climbing reader for the ASCII operator subset, checking that random trees read back to the same tree. This stays test-only and is not the parser of §11.

**Done when:** all of the above are green and the demo strings in this document match the tests exactly.

### Later milestones (one PR each)

- **M2:** `LinearCombinationPrintable` internals → presenters; migrate hypercomplex families one by one (complex, quaternion, octonion, …), updating their expected strings per PR. Replace `liftPrintablePretty`/`Strict` with `matrix(...)`.
- **M3:** law failure messages build `MathExpr` (fixes the §2 bug). Start with `AssociativityLaw`, then the other property laws.
- **M4:** grow `MathSymbols`, slim down `Symbols` (moving constants that are really operator notations into `InfixOp`s).

---

## 11. Deferred work (explicit)

- **Parsing** and round-trip laws. Needs an explicitly lossless format and a parser per domain; rounded numbers, `Elided` and `Opaque` can never round-trip.
- **Typed `Op.symbol`** (`BinOp.symbol` becoming a `Symbol` or `InfixOp`). Strings stay until M4 shows the shape.
- **2D layout:** stacked Unicode fractions, multi-line grid cells, baselines, block matrices nested in expressions.
- **Kotlin surface DSL** (`math { … }` with operator overloading).
- **Sum splicing** (`+ (3 − i)` → `+ 3 − i`) as an opt-in presenter option.
- A Kotlin-like backend (#91's `KotlinStyle`: `inv(x)`, `a * b`).
- Overline conjugation (`x̄`, combining characters), MathML, HTML, ANSI colour, LaTeX `smallmatrix` for inline matrices.
- Tailoring of East Asian Ambiguous widths in `TextWidth`.

---

## 12. Open questions (each with a suggested default)

1. **Minus sign in Unicode output:** `−` (U+2212, typographically right) or `-` (today; greppable, copy-pastes into code)? *Suggest `−`, with a `RenderConfig.unicodeMinus` switch.* This changes every hypercomplex expected string during M2.
2. **Imaginary unit spelling:** `i` or today's `I` (`Symbols.IMAGINARY_I`)? *Suggest `i`/`j`/`k`.* It's a one-line `Symbol` change either way.
3. **Matrix column alignment:** right (today), left, or centred? *Suggest right for numbers, with `Align` per column available.*
4. **ASCII subscripts:** `e1` or `e_1`? *Suggest `e1`* (shorter; R7 already separates products with `*`).
5. **Names:** `MathExpr` / `Presenter` / `Doc` / `MathSymbols`, OK?
6. ~~Where this doc lives~~ Decided: `docs/design/printable-redesign.md` on branch `K91`.
