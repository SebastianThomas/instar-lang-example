# One play, one specialized duration calculator

The script is known when we generate code; the audience is known later.
Can a reusable description of the script become a small timing function?

Every lesson uses this exact play:

```text
Prologue:        (10 + 20) seconds + applause
Chorus:          60 seconds + applause
Chorus again:    60 seconds + applause
Optional encore: 20 seconds + applause, if requested
```

The runtime inputs are `applause` (seconds per occurrence) and `encore`
(the audience's Boolean decision). We assume equal applause after every part.
With applause = 5, the duration is 165 without an encore and 190 with one.
The script needs no recursion, arrays, strings, or mutable references.

## Running and reading

> **At a glance:** One script throughout · six runnable lessons · optimization
> variants preserve duration · known script now, audience inputs later

```bash
sdk env
sbt run
sbt 'runMain theatre.V01Script 5 false'
sbt 'runMain theatre.CpsComparison'
sbt 'runMain theatre.Verify'
```

Sources live under `src/main/scala/theatre/`. `Lesson.scala` handles flag
selection, printing, and execution. `Play.duration` is the independent direct
Scala specification shared by every lesson; `Tour.scala` runs the sequence.

`Verify` checks every optimization variant for applause durations 0–100 and both
encore decisions: 2,626 cases. It also checks for the intended removal of calls,
arithmetic, conditions, and unused helpers, plus movement of the hoisted helper.

Each `optimizationVariants` entry contains a label and enabled flags. It changes
how the script is simplified, not which play is performed. The empty selection
still performs staging, let-insertion, and baseline propagation of literals.

The output is curried: `applause => encore => duration`. The runner generates its
AST, then applies that already generated code to audience inputs using Instar's
interpreter. It does not regenerate the script for execution or compile JVM bytecode.

## Comparing output and preparing slides

> **At a glance:** Saved before/after pairs · every intermediate variant ·
> six runnable fragments · complete generated code, including every let

The ready-made [output index](outputs/README.md) links all full examples and lists
the flags used. For each lesson, `before` is its first variant and `after` its
last; a baseline may already include optimizations introduced earlier.

```bash
diff -u outputs/V05CollectedTimings.before.txt outputs/V05CollectedTimings.after.txt
sbt 'runMain theatre.Export'
```

Export regenerates these files and the numbered intermediate variants in
`outputs/variants/`. Files contain code only, with no headings or timing results
to clutter the diff. Upstream variable suffixes can still change when bindings
are removed.

For a slide, use [SLIDES.md](outputs/SLIDES.md) or the corresponding pair in
`outputs/slides/`. Each is an executable fragment of the theatre example with
one transformation to explain. Its result is a fragment's duration, not the
complete play. The V02 fragment isolates CSE; use the full V02 program to explain
the preceding specialization of `scene`, `sequence`, and `twice`.

```bash
sbt 'runMain theatre.SlideExamples V02Composition'
diff -u outputs/slides/V02Composition.before.txt outputs/slides/V02Composition.after.txt
```

Slide output uses Instar's original pretty-printer, just like the full lessons.
Every generated let, returned variable, and scope remains visible. Bindings
disappear only when the selected evaluator optimizations remove them; the display
performs no simplification. We keep the source programs small rather than enforce
a line-count limit. The files under `outputs/slides/raw/` are now identical copies
retained for existing links. The small AST programs are collected in
`src/main/scala/theatre/SlideExamples.scala`.

## 01: write out the script — staging, let-insertion, and folding

> **At a glance:** Fixed scene lengths · unknown audience inputs ·
> `10 + 20` → `30` · residual operations receive let-bindings

Run `sbt 'runMain theatre.V01Script'`; read `V01Script.scala`.
Slide companion: [prologue folding](outputs/SLIDES.md#v01script).
`EApp1` calls the generator with the rehearsal plan, and `ECond1` selects one or
two choruses. The example selects two. Reuse the generated calculator for each
performance with that plan and supply applause and encore at runtime.

Two `ELift(ELam(...))` layers generate the audience-input functions.
Their parameters become code variables. `ENum2(60)` produces code for the literal
60; `EBinOp2` requests a residual operation; `ECond2` constructs the later
encore decision. The chorus choice and `10 + 20` are both static. `EBinOp1`
computes 30, and `ELift` places it in the runtime code. This happens with every
optimization flag off. In the separate folding fragment, the sum is deliberately
deferred so `rewriting` has a runtime addition to remove.

Let-insertion names the emitted operations in evaluation order.
We did not write those residual lets ourselves. The optimizing evaluator keeps
constants atomic, whereas the earlier core evaluators also bind lifted literals.

Try applause 0 and 10 with both encore choices. Every variant must agree.

## 02: describe the script with functions — specialization and CSE

> **At a glance:** `scene`, `sequence`, `twice` · apply known functions now ·
> composition disappears without inlining flags · share repeated duration arithmetic

Run `sbt 'runMain theatre.V02Composition'`; read `V02Composition.scala`.
Slide companion: [repeated chorus arithmetic](outputs/SLIDES.md#v02composition).
The same main act is assembled using nonrecursive functions:

```scala
scene(seconds)        = applause => seconds + applause
sequence(left, right) = applause => left(applause) + right(applause)
twice(part)           = sequence(part, part)

mainAct = sequence(scene(10 + 20), twice(scene(60)))
```

This is explanatory pseudocode. In the file these are ordinary **Instar lambdas**,
bound with `ELet`. Applications use `EApp1`: Instar executes them in the first
stage. The functions accept code-valued applause arguments and construct
delayed arithmetic with `EBinOp2`.

`scene` receives a first-stage integer and lifts it when combining it with
applause. The prologue's `10 + 20` now uses `EBinOp1` with `ENum1` operands,
so it executes immediately without folding. Passing `ENum2` code values to
static numeric arithmetic would mix the stages incorrectly.

The first output has no calls to `scene`, `sequence`, or `twice`, despite having
no residual inlining flag enabled. Composition has been specialized away.
This preserves the motivation of `power(x, 4)` without a recursive object-language
definition: specialize a generic construction using known structure.

It still computes `60 + applause` twice. CSE shares that pure calculation:

```text
let chorus = 60 + applause in chorus + chorus
```

The chorus is still performed twice. Sharing its *duration calculation* is valid;
merging two actual cues that play music would remove a performance. This gives
a concrete reason for effect-aware optimization.

## 03: retain a generated helper — inlining, renormalization, and DCE

> **At a glance:** Later helper calls · inline → expose arithmetic → share with CSE
> → eliminate unused helper · renormalize inserted bindings

Run `sbt 'runMain theatre.V03ResidualHelper'`; read `V03ResidualHelper.scala`.
Slide companion: [one chorus helper call](outputs/SLIDES.md#v03residualhelper).
The same chorus is now a lifted helper called using `EApp2`. This is a deliberate
change in staging compared with version 02, with no change in the duration.

Three variants show how the optimizations interact:

1. Folding and CSE retain both calls. Instar conservatively treats applications
   as impure; it does not infer this particular helper's purity.
2. `fun-inline` substitutes the helper body at the call sites. Its arithmetic
   becomes visible, so CSE shares the duplicate `60 + applause`.
3. `dce` removes the helper definition once its last use disappears.

The body already contains lets. `renormalize` substitutes the argument and
replays the inserted bindings through `reflect`, integrating them with the caller
and exposing them to optimization. Removing calls and removing the unused helper
are separate operations; the middle output makes that distinction visible.

## 04: the script permits an encore — simplify a known condition

> **At a glance:** Known permission: true · later request: unknown ·
> remove only the permission check · keep the encore calculation in its branch

Slide companion: [known permission and unknown request](outputs/SLIDES.md#v04encore).

Run `sbt 'runMain theatre.V04Encore'`. It reuses version 03's script with a
guard representing the fixed script's permission for an encore:

```text
if scriptPermitsEncore then
  if audienceRequestsEncore then 20 + applause else 0
else
  0
```

Permission is always true for this play. We deliberately use
`ECond2(EBool2(true), ...)` to observe `simp-cond` removing the outer condition.
The unknown audience decision remains. Using `ECond1(EBool1(true), ...)`
would select the branch during first-stage evaluation without that optimization.
The redundant dynamic guard is a teaching device.

`20 + applause` belongs inside the audience's encore branch; the final addition
belongs after the conditional. `reify` delimits branch construction. A scoped
code cache must not leak a branch-local variable into a sibling or outer scope.
The unused chorus helper already demonstrates DCE, so no artificial audit
calculation is needed.

## 05: collect the script's timings — partially static arithmetic

> **At a glance:** Constants mixed with unknown applause ·
> `(30 + a) + ((60 + a) + (60 + a))` → `150 + 3 * a`

Slide companion: [two constants separated by applause](outputs/SLIDES.md#v05collectedtimings).

Run `sbt 'runMain theatre.V05CollectedTimings'`. The source is exactly version
04's; only the enabled optimizations change.

Local folding evaluates operations on known constants. Here the scene lengths
remain separated by unknown applause. The `ps` ring representation collects
constant and dynamic arithmetic across those boundaries. Conceptually:

```text
λ applause. λ encore.
  let main = 150 + 3 * applause in
  let extra = if encore then 20 + applause else 0 in
  main + extra
```

Actual output has intermediate lets, generated names, and possibly reordered
additions. The audience conditional remains. DCE removes bindings made obsolete
by normalization. In the artifact, `ps` handles partially static ring arithmetic
(addition/multiplication); this does not imply arbitrary floating-point
reassociation or division obeys the same rules.

## 06: retain and move the helper — lambda hoisting

> **At a glance:** Alternative to inlining · helper captures no audience inputs ·
> move its definition outside the audience lambdas · dependent work stays inside

Slide companion: [moving one retained helper](outputs/SLIDES.md#v06hoistedhelper).

Run `sbt 'runMain theatre.V06HoistedHelper'`. The source remains version 04's.
Inlining is disabled in both variants so that a helper remains to study.

The helper `a => 60 + a` depends on its own argument and a fixed duration, not the
outer calculator's parameters. `lam-hoist` moves its definition outside both
audience lambdas. Its calls still depend on applause. Other pure calculations
may also move across a lambda whose argument they do not depend on; inspect
the scope boundaries as well as the helper.

Free variables determine independence. Capturing an outer audience input would
prevent moving the helper outside that input's binder. Hoisting is an alternative
to complete inlining: once a helper disappears, there is no definition to hoist.

A runtime that reuses the calculator closure can avoid repeatedly constructing
the helper. Our runner evaluates the residual AST for each sample; it verifies
the transformation, not closure-allocation savings.

## The same play through stateful, 1-CPS, and 2-CPS evaluation

> **At a glance:** Identical core output · mutable buffer → pending host returns
> → explicit assembly continuation · 1-CPS works · 2-CPS exposes the remaining control

Run `sbt 'runMain theatre.CpsComparison'`. The same version 01 play is expressed
in `instar.Expr`, the core AST shared by the three early evaluators. The optimizer
uses the separate `instar.syntax.Expr` type. All three core evaluators generate
identical code, including their extra literal bindings, and calculate the same
duration as the other lessons.

Focus on the prologue. Omitting literal-only bindings for readability:

```text
let fixed = 10 + 20 in
let prologue = fixed + applause in
... rest of the duration calculation ...
```

The stateful evaluator appends bindings to a mutable buffer. It saves and replaces
the buffer for each lambda body or conditional branch, then restores the outer one.

The 1-CPS implementation removes that buffer. Its `reflect` has this shape:

```text
reflect(rhs, k):
  x = fresh()
  body = k(Code(x))
  return Code(let x = rhs in body)
```

When it discovers `fixed`, its continuation generates `prologue` and the remaining
play. Only after the continuation returns can it wrap the body in `let fixed`.
The nested returns hold the pending work:

```text
discover fixed → discover prologue → generate the rest
                                       ↓
wrap fixed    ← wrap prologue     ← receive the finished body
```

This already supports functional let-insertion. The continuation call is not in
tail position: a surrounding let must still be assembled after it returns.
The second CPS transformation makes that remaining return structure explicit:

```text
reflect(rhs, k, gamma):
  x = fresh()
  return k(Code(x), body => gamma(Code(let x = rhs in body)))
```

Starting from identity, the assembly continuations become:

```text
gamma1(body) = let fixed = 10 + 20 in body
gamma2(body) = gamma1(let prologue = fixed + applause in body)
```

`k` describes how to continue with the generated value. `gamma` describes how to
assemble the enclosing bindings. Calling `k` can now be in tail position because
the pending wrapping work is passed explicitly.

The encore adds a scope boundary:

```text
let extra = if encore then
              let encoreDuration = 20 + applause in encoreDuration
            else 0
in let total = main + extra in total
```

The then-branch must finish before it becomes part of the conditional;
`encoreDuration` must not escape. `reify` delimits that local construction and
passes the finished expression back to the outer generation. Both CPS variants
do this; 2-CPS exposes assembly control that 1-CPS leaves in host-language returns.

Two qualifications matter:

- Both concrete upstream implementations still use a mutable fresh-name counter.
  Removing the mutable binding buffer does not make every implementation detail
  pure. A fully pure implementation would also thread a name supply.
- Tail-positioned higher-order calls do not guarantee JVM stack safety. Scala
  generally does not eliminate these calls; a trampoline or explicitly looped
  abstract machine would be needed for that guarantee.

Read `reflect`, `reify`, lambda lifting, and the dynamic conditional in upstream
`OneCPS.scala` and `TwoCPS.scala`. Then inspect `reflectDce` in `TwoCPSOpt.scala`:
it waits for the completed body before deciding whether the binding is used.
The assembly continuation has a particularly tangible purpose there.

## Why this play works as a teaching example

> **At a glance:** Known script + later audience · composition without recursion ·
> repeated duration ≠ repeated effect · one result throughout the presentation

This theatre scenario was designed for this repository. It preserves the useful
part of the original power-specialization idea: a generic description becomes
a specialized function when some input is known. Here that input is a composition
of scenes, with `twice` expressed through higher-order functions rather than recursion.

The chorus supplies CSE; the helper supplies inlining and DCE; the encore supplies
conditional scope; mixed timings supply partially static arithmetic. Hoisting
offers a second way to treat the same helper. Every version computes the same play.

The pattern is common in staging research. The
[official LMS tutorials](https://scala-lms.github.io/tutorials/) use powers,
regular-expression matchers, SQL engines, and FFTs. Our fixed script plays the
role of a fixed regex or known transform structure; audience data arrives later.

This is a timing calculator, not a script parser or stage-cue executor.
Recursion, mutable references, call-by-name, and intensional inspection are
outside this sequence. The split prologue and known dynamic encore guard are
deliberate teaching devices.

Output keeps upstream fresh identifiers. Their suffixes can differ across
optimization variants; compare operations and binding scopes. Earlier pricing
and scoring experiments are preserved under `archive/`, outside the active build.
