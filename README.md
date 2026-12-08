# Show Time Calculator

A multi-stage programming example for *Let It Be Optimized* (ICFP 2026).
Generate a calculator for the running order once, then give it each audience’s
applause duration and encore decision.

## Run

Requires JDK 17 and sbt. The first build fetches the pinned paper artifact.

```sh
sbt run                           # all six lessons, 5 s of applause, encore
sbt 'runMain theatre.V01Script'    # the staged calculator
sbt 'runMain theatre.Playground'   # edit Playground.scala and generate code
sbt 'runMain theatre.Verify'       # duration and evaluator checks
sbt 'runMain theatre.Export'       # generate before/after outputs
```

The [walkthrough](WALKTHROUGH.md) explains the stages and optimizations.
The [Python](references/duration.py) and [Rust](references/duration.rs) scripts
show the direct calculation with arguments `(repeat_chorus, applause, encore)`.

## Try λ₂

In [duration.instar](references/duration.instar), the `fun@1` generator takes
`repeatChorus`. `10 +@1 20` evaluates during generation and `lift[2]` makes its
result available at runtime. The two `fun@2` parameters take audience inputs.
With 5 s of applause per number, `generate(true)@1` gives **165 s** without an
encore and **190 s** with one. Try `generate(false)@1` for one chorus.

Run `sbt 'run ../instar-lang-example/references/duration.instar'` from a sibling
checkout of the [Instar parser revision](https://github.com/instar-lang/instar-lang/tree/4bacd84ab8909ac2ab568b2bbaa3b821b8e51d79).
